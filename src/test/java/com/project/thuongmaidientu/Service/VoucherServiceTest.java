package com.project.thuongmaidientu.Service;

import com.project.thuongmaidientu.Model.Category;
import com.project.thuongmaidientu.Model.Order;
import com.project.thuongmaidientu.Model.Product;
import com.project.thuongmaidientu.Model.User;
import com.project.thuongmaidientu.Model.Voucher;
import com.project.thuongmaidientu.Repository.CategoryRepository;
import com.project.thuongmaidientu.Repository.ProductRepository;
import com.project.thuongmaidientu.Repository.UserRepository;
import com.project.thuongmaidientu.Repository.VoucherRepository;
import com.project.thuongmaidientu.Service.VoucherService.AvailableVoucher;
import com.project.thuongmaidientu.Service.VoucherService.VoucherForm;
import com.project.thuongmaidientu.Service.VoucherService.VoucherResult;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Voucher kiểu Shopee: danh sách voucher khả dụng ở trang thanh toán, thời gian áp dụng, phạm vi sản phẩm/danh
 * mục, đơn tối thiểu, số lượng (kể cả khi nhiều đơn đặt cùng lúc), mỗi khách 1 lần, hoàn lượt khi hủy đơn.
 */
@SpringBootTest
@ActiveProfiles("test")
class VoucherServiceTest {

    private static final Set<Long> NONE = Set.of();

    @Autowired private VoucherService voucherService;
    @Autowired private VoucherRepository voucherRepository;
    @Autowired private OrderService orderService;
    @Autowired private CartService cartService;
    @Autowired private ProductRepository productRepository;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private PlatformTransactionManager transactionManager;

    // ---------- dữ liệu mẫu ----------

    private User newUser() {
        return userRepository.save(User.builder()
                .email("voucher-" + UUID.randomUUID() + "@example.com")
                .password("123456").fullName("Voucher Test").role("ROLE_USER").build());
    }

    private Category newCategory() {
        return categoryRepository.save(Category.builder().name("DM voucher " + UUID.randomUUID()).build());
    }

    private Product newProduct(int stock, String price, Category category) {
        return productRepository.save(Product.builder()
                .name("SP voucher " + UUID.randomUUID())
                .price(new BigDecimal(price)).discountPercent(0)
                .stockQuantity(stock).category(category).build());
    }

    private HttpSession cartOf(User user, Object... productAndQty) {
        HttpSession session = new MockHttpSession();
        session.setAttribute("currentUser", user);
        for (int i = 0; i < productAndQty.length; i += 2) {
            cartService.add(session, ((Product) productAndQty[i]).getId(), (Integer) productAndQty[i + 1]);
        }
        return session;
    }

    private Voucher newVoucher(String type, String value, String max, String min, LocalDateTime start, LocalDateTime end,
                               Integer quantity, Set<Long> productIds, Set<Long> categoryIds) {
        return voucherService.create(new VoucherForm("Voucher test " + UUID.randomUUID(), type, new BigDecimal(value),
                max == null ? null : new BigDecimal(max), min == null ? null : new BigDecimal(min),
                start, end, quantity, true, productIds, categoryIds));
    }

    /** Các hàm đọc giỏ hàng cần chạy trong 1 transaction (quan hệ lazy), giống lúc chạy thật qua web. */
    private <T> T inTransaction(java.util.function.Supplier<T> action) {
        return new TransactionTemplate(transactionManager).execute(status -> action.get());
    }

    private VoucherResult evaluateAt(String code, User user, HttpSession session, LocalDateTime now) {
        return inTransaction(() -> voucherService.evaluate(code, user, cartService.getItems(session), now));
    }

    private List<AvailableVoucher> availableFor(User user, HttpSession session) {
        return inTransaction(() -> voucherService.listAvailable(user, cartService.getItems(session)));
    }

    private int stockOf(Product product) {
        return productRepository.findById(product.getId()).orElseThrow().getStockQuantity();
    }

    private Order place(HttpSession session, User user, String code) {
        return orderService.placeOrder(session, user, "Người nhận", "0900000000", "Hà Nội", null, null, null, "COD", code);
    }

    // ---------- danh sách voucher khách nhìn thấy ----------

    @Test
    void danhSachChiGomVoucherKhaDungVaGhiRoLyDoVoucherChuaDuDieuKien() {
        User user = newUser();
        HttpSession session = cartOf(user, newProduct(5, "1000000", newCategory()), 1);
        LocalDateTime now = LocalDateTime.now();

        Voucher usable = newVoucher("PERCENT", "10", null, null, null, null, null, NONE, NONE);
        Voucher needMore = newVoucher("FIXED", "50000", null, "1500000", null, null, null, NONE, NONE);
        Voucher expired = newVoucher("FIXED", "50000", null, null, now.minusDays(10), now.minusDays(1), null, NONE, NONE);
        Voucher notStarted = newVoucher("FIXED", "50000", null, null, now.plusDays(1), now.plusDays(5), null, NONE, NONE);
        Voucher outOfStock = newVoucher("FIXED", "50000", null, null, null, null, 1, NONE, NONE);
        User other = newUser();
        place(cartOf(other, newProduct(5, "1000000", newCategory()), 1), other, outOfStock.getCode()); // dùng hết 1/1 lượt

        List<AvailableVoucher> list = availableFor(user, session);

        assertThat(list).extracting(item -> item.voucher().getCode())
                .contains(usable.getCode(), needMore.getCode())
                .doesNotContain(expired.getCode(), notStarted.getCode(), outOfStock.getCode());
        AvailableVoucher usableItem = list.stream().filter(i -> i.voucher().getCode().equals(usable.getCode())).findFirst().orElseThrow();
        AvailableVoucher needMoreItem = list.stream().filter(i -> i.voucher().getCode().equals(needMore.getCode())).findFirst().orElseThrow();
        assertThat(usableItem.eligible()).isTrue();
        assertThat(usableItem.discountAmount()).isEqualByComparingTo("100000");
        assertThat(needMoreItem.eligible()).isFalse();
        assertThat(needMoreItem.reason()).contains("Mua thêm");
        // voucher dùng được luôn xếp trước voucher chưa đủ điều kiện
        assertThat(list.indexOf(usableItem)).isLessThan(list.indexOf(needMoreItem));
    }

    @Test
    void voucherDaDungKhongConHienTrongDanhSachCuaKhachDo() {
        User user = newUser();
        Voucher voucher = newVoucher("FIXED", "50000", null, null, null, null, null, NONE, NONE);
        place(cartOf(user, newProduct(5, "1000000", newCategory()), 1), user, voucher.getCode());

        HttpSession nextCart = cartOf(user, newProduct(5, "1000000", newCategory()), 1);
        assertThat(availableFor(user, nextCart)).extracting(item -> item.voucher().getCode()).doesNotContain(voucher.getCode());
        // khách khác vẫn thấy
        User other = newUser();
        HttpSession otherCart = cartOf(other, newProduct(5, "1000000", newCategory()), 1);
        assertThat(availableFor(other, otherCart)).extracting(item -> item.voucher().getCode()).contains(voucher.getCode());
    }

    // ---------- thời gian áp dụng ----------

    @Test
    void chiDungDuocTrongKhoangThoiGianApDung() {
        User user = newUser();
        HttpSession session = cartOf(user, newProduct(5, "1000000", newCategory()), 1);
        LocalDateTime start = LocalDateTime.of(2026, 12, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 31, 23, 59);
        Voucher voucher = newVoucher("PERCENT", "10", null, null, start, end, null, NONE, NONE);

        assertThatThrownBy(() -> evaluateAt(voucher.getCode(), user, session, start.minusMinutes(1)))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("chưa đến thời gian");
        assertThatThrownBy(() -> evaluateAt(voucher.getCode(), user, session, end.plusMinutes(1)))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("hết hạn");
        assertThat(evaluateAt(voucher.getCode(), user, session, start.plusDays(1)).discountAmount()).isEqualByComparingTo("100000");
        // Đúng mốc bắt đầu và kết thúc vẫn được dùng
        assertThat(evaluateAt(voucher.getCode(), user, session, start).discountAmount()).isEqualByComparingTo("100000");
        assertThat(evaluateAt(voucher.getCode(), user, session, end).discountAmount()).isEqualByComparingTo("100000");
    }

    @Test
    void voucherBiTatHoacKhongTonTaiThiTuChoi() {
        User user = newUser();
        HttpSession session = cartOf(user, newProduct(5, "1000000", newCategory()), 1);
        Voucher voucher = newVoucher("FIXED", "50000", null, null, null, null, null, NONE, NONE);
        voucherService.update(voucher.getId(), new VoucherForm("Đã tắt", "FIXED", new BigDecimal("50000"),
                null, null, null, null, null, false, NONE, NONE));

        assertThatThrownBy(() -> evaluateAt(voucher.getCode(), user, session, LocalDateTime.now()))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("không tồn tại hoặc đã ngừng");
        assertThatThrownBy(() -> evaluateAt("KHONGCOMA", user, session, LocalDateTime.now()))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("không tồn tại hoặc đã ngừng");
    }

    // ---------- phạm vi sản phẩm / danh mục ----------

    @Test
    void voucherTheoSanPhamChiGiamSanPhamDuocChon() {
        User user = newUser();
        Category category = newCategory();
        Product a = newProduct(5, "1000000", category);
        Product b = newProduct(5, "500000", category);
        HttpSession session = cartOf(user, a, 1, b, 1);

        Voucher onlyA = newVoucher("PERCENT", "10", null, null, null, null, null, Set.of(a.getId()), NONE);
        VoucherResult result = evaluateAt(onlyA.getCode(), user, session, LocalDateTime.now());
        assertThat(result.eligibleSubtotal()).isEqualByComparingTo("1000000");
        assertThat(result.discountAmount()).isEqualByComparingTo("100000");

        Voucher notInCart = newVoucher("PERCENT", "10", null, null, null, null, null,
                Set.of(newProduct(5, "100000", category).getId()), NONE);
        assertThatThrownBy(() -> evaluateAt(notInCart.getCode(), user, session, LocalDateTime.now()))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("một số sản phẩm");
    }

    @Test
    void voucherTheoDanhMucChiGiamSanPhamThuocDanhMuc() {
        User user = newUser();
        Category phones = newCategory();
        Category accessories = newCategory();
        HttpSession session = cartOf(user, newProduct(5, "1000000", phones), 1, newProduct(5, "500000", accessories), 1);

        Voucher voucher = newVoucher("PERCENT", "10", null, null, null, null, null, NONE, Set.of(accessories.getId()));
        VoucherResult result = evaluateAt(voucher.getCode(), user, session, LocalDateTime.now());

        assertThat(result.eligibleSubtotal()).isEqualByComparingTo("500000");
        assertThat(result.discountAmount()).isEqualByComparingTo("50000");
    }

    @Test
    void donToiThieuTinhTrenPhanHangDuocApDung() {
        User user = newUser();
        Category phones = newCategory();
        Category accessories = newCategory();
        HttpSession session = cartOf(user, newProduct(5, "1000000", phones), 1, newProduct(5, "500000", accessories), 1);

        Voucher strict = newVoucher("FIXED", "20000", null, "600000", null, null, null, NONE, Set.of(accessories.getId()));
        assertThatThrownBy(() -> evaluateAt(strict.getCode(), user, session, LocalDateTime.now()))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("Mua thêm");

        Voucher lenient = newVoucher("FIXED", "20000", null, "400000", null, null, null, NONE, Set.of(accessories.getId()));
        assertThat(evaluateAt(lenient.getCode(), user, session, LocalDateTime.now()).discountAmount()).isEqualByComparingTo("20000");
    }

    // ---------- đặt hàng / hủy đơn ----------

    @Test
    void datHangApDungVoucherVaHuyDonThiHoanLuotDung() {
        User user = newUser();
        Product product = newProduct(5, "1000000", newCategory());
        HttpSession session = cartOf(user, product, 2);
        // 10% của 2.000.000 = 200.000 nhưng bị chặn ở 150.000
        Voucher voucher = newVoucher("PERCENT", "10", "150000", null, null, null, 10, NONE, NONE);

        Order order = place(session, user, voucher.getCode());

        assertThat(order.getDiscountAmount()).isEqualByComparingTo("150000");
        assertThat(order.getTotalAmount()).isEqualByComparingTo("1850000");
        assertThat(order.getVoucherCode()).isEqualTo(voucher.getCode());
        assertThat(voucherRepository.findById(voucher.getId()).orElseThrow().getUsedCount()).isEqualTo(1);
        assertThat(stockOf(product)).isEqualTo(3);

        orderService.updateStatus(order.getId(), "DA_HUY", null, null, "Khách đổi ý");

        assertThat(voucherRepository.findById(voucher.getId()).orElseThrow().getUsedCount()).isZero();
        assertThat(stockOf(product)).isEqualTo(5);
    }

    @Test
    void khongChonVoucherThiDonKhongGiamGia() {
        User user = newUser();
        Order order = place(cartOf(user, newProduct(5, "1000000", newCategory()), 1), user, null);

        assertThat(order.getDiscountAmount()).isEqualByComparingTo("0");
        assertThat(order.getVoucherCode()).isNull();
        assertThat(order.getTotalAmount()).isEqualByComparingTo("1000000");
    }

    @Test
    void voucherKhongHopLeThiBaoLoiVaKhongTruKho() {
        User user = newUser();
        Product product = newProduct(5, "1000000", newCategory());
        HttpSession session = cartOf(user, product, 2);

        assertThatThrownBy(() -> place(session, user, "KHONGTONTAI"))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("không tồn tại");

        assertThat(stockOf(product)).isEqualTo(5);
        assertThat(cartService.getItems(session)).hasSize(1); // giỏ hàng còn nguyên để khách chọn lại
    }

    @Test
    void hetHangGiuaChungThiLuotDungVoucherCungDuocHoan() {
        User user = newUser();
        Product product = newProduct(1, "1000000", newCategory());
        HttpSession session = cartOf(user, product, 1);
        Voucher voucher = newVoucher("FIXED", "50000", null, null, null, null, 5, NONE, NONE);
        // Người khác mua mất sản phẩm cuối cùng trước khi khách này bấm đặt hàng
        User rival = newUser();
        place(cartOf(rival, product, 1), rival, null);

        assertThatThrownBy(() -> place(session, user, voucher.getCode())).isInstanceOf(IllegalStateException.class);

        assertThat(voucherRepository.findById(voucher.getId()).orElseThrow().getUsedCount()).isZero();
    }

    @Test
    void moiKhachChiDungMoiVoucherMotLan() {
        User user = newUser();
        Voucher voucher = newVoucher("FIXED", "50000", null, null, null, null, null, NONE, NONE);

        Order first = place(cartOf(user, newProduct(5, "1000000", newCategory()), 1), user, voucher.getCode());

        Product second = newProduct(5, "1000000", newCategory());
        HttpSession secondCart = cartOf(user, second, 1);
        assertThatThrownBy(() -> place(secondCart, user, voucher.getCode()))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("đã dùng voucher này");
        assertThat(stockOf(second)).isEqualTo(5);

        // Đơn đầu bị hủy thì không còn tính là đã dùng
        orderService.updateStatus(first.getId(), "DA_HUY", null, null, "Đổi ý");
        assertThat(place(secondCart, user, voucher.getCode()).getDiscountAmount()).isEqualByComparingTo("50000");
    }

    // ---------- đồng thời ----------

    /**
     * Bài kiểm tra quan trọng nhất của voucher: 5 khách cùng đặt hàng với 1 voucher chỉ còn 2 lượt. Câu UPDATE
     * nguyên tử phải đảm bảo đúng 2 đơn thành công; 3 đơn còn lại bị từ chối TRƯỚC khi trừ kho nên kho không lệch.
     */
    @Test
    void nhieuDonCungLucKhongVuotSoLuongVoucher() throws InterruptedException {
        int buyers = 5;
        int quantity = 2;
        Voucher voucher = newVoucher("FIXED", "50000", null, null, null, null, quantity, NONE, NONE);
        Category category = newCategory();
        List<User> users = new ArrayList<>();
        List<Product> products = new ArrayList<>();
        List<HttpSession> sessions = new ArrayList<>();
        for (int i = 0; i < buyers; i++) {
            User user = newUser();
            Product product = newProduct(5, "1000000", category);
            users.add(user);
            products.add(product);
            sessions.add(cartOf(user, product, 1));
        }

        ExecutorService executor = Executors.newFixedThreadPool(buyers);
        CountDownLatch ready = new CountDownLatch(buyers);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(buyers);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();
        for (int i = 0; i < buyers; i++) {
            int index = i;
            executor.submit(() -> {
                try {
                    ready.countDown();
                    start.await();
                    place(sessions.get(index), users.get(index), voucher.getCode());
                    success.incrementAndGet();
                }
                catch (Exception exception) {
                    rejected.incrementAndGet();
                }
                finally {
                    done.countDown();
                }
                return null;
            });
        }
        ready.await();
        start.countDown();
        done.await(60, TimeUnit.SECONDS);
        executor.shutdown();

        assertThat(success.get()).isEqualTo(quantity);
        assertThat(rejected.get()).isEqualTo(buyers - quantity);
        assertThat(voucherRepository.findById(voucher.getId()).orElseThrow().getUsedCount()).isEqualTo(quantity);
        int totalStock = products.stream().mapToInt(this::stockOf).sum();
        assertThat(totalStock).isEqualTo(buyers * 5 - quantity); // chỉ các đơn thành công mới trừ kho
    }

    // ---------- dữ liệu quản trị ----------

    @Test
    void taoVoucherTuSinhMaVaKhongTrung() {
        Voucher a = newVoucher("FIXED", "10000", null, null, null, null, null, NONE, NONE);
        Voucher b = newVoucher("FIXED", "10000", null, null, null, null, null, NONE, NONE);

        assertThat(a.getCode()).startsWith("VC").hasSize(10);
        assertThat(a.getCode()).isNotEqualTo(b.getCode());
    }

    @Test
    void adminNhapDuLieuSaiThiBiTuChoi() {
        LocalDateTime now = LocalDateTime.now();
        assertThatThrownBy(() -> voucherService.create(new VoucherForm(" ", "FIXED", BigDecimal.TEN,
                null, null, null, null, null, true, NONE, NONE)))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("tên voucher");
        assertThatThrownBy(() -> voucherService.create(new VoucherForm("Giảm quá tay", "PERCENT", new BigDecimal("120"),
                null, null, null, null, null, true, NONE, NONE)))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("100");
        assertThatThrownBy(() -> voucherService.create(new VoucherForm("Ngày ngược", "FIXED", BigDecimal.TEN,
                null, null, now.plusDays(2), now.plusDays(1), null, true, NONE, NONE)))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("sau thời gian bắt đầu");
        assertThatThrownBy(() -> voucherService.create(new VoucherForm("Loại lạ", "ABC", BigDecimal.TEN,
                null, null, null, null, null, true, NONE, NONE)))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("PERCENT hoặc FIXED");
    }

    @Test
    void khongHaSoLuongThapHonSoLuotDaDung() {
        Voucher voucher = newVoucher("FIXED", "50000", null, null, null, null, 5, NONE, NONE);
        User first = newUser();
        User second = newUser();
        place(cartOf(first, newProduct(5, "1000000", newCategory()), 1), first, voucher.getCode());
        place(cartOf(second, newProduct(5, "1000000", newCategory()), 1), second, voucher.getCode());

        assertThatThrownBy(() -> voucherService.update(voucher.getId(), new VoucherForm("Sửa", "FIXED",
                new BigDecimal("50000"), null, null, null, null, 1, true, NONE, NONE)))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("số lượt đã dùng");
    }
}