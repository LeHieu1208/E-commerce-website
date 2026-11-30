package com.project.thuongmaidientu.Service;

import com.project.thuongmaidientu.Model.CartItem;
import com.project.thuongmaidientu.Model.Product;
import com.project.thuongmaidientu.Model.User;
import com.project.thuongmaidientu.Model.Voucher;
import com.project.thuongmaidientu.Repository.OrderRepository;
import com.project.thuongmaidientu.Repository.VoucherRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Voucher kiểu Shopee: khách KHÔNG nhập mã. Ở trang thanh toán hệ thống liệt kê các voucher đang dùng được
 * (listAvailable), khách chạm chọn một cái; khi đặt hàng server kiểm tra lại và trừ lượt (redeem).
 * Mã (code) chỉ là định danh nội bộ do hệ thống tự sinh, khách không nhìn thấy.
 * Quy tắc: mỗi khách dùng mỗi voucher 1 lần, mỗi đơn áp dụng 1 voucher.
 *
 * Lỗi nghiệp vụ khách gặp -> IllegalStateException (cùng kiểu OrderService đang dùng, controller đã bắt sẵn).
 * Lỗi dữ liệu admin nhập -> IllegalArgumentException (ApiExceptionHandler trả 400).
 */
@Service
public class VoucherService {

    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_SCHEDULED = "SCHEDULED";
    public static final String STATUS_EXPIRED = "EXPIRED";
    public static final String STATUS_EXHAUSTED = "EXHAUSTED";
    public static final String STATUS_DISABLED = "DISABLED";

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    /** Voucher đã được kiểm tra hợp lệ + số tiền được giảm + phần tiền hàng được áp dụng. */
    public record VoucherResult(Voucher voucher, BigDecimal discountAmount, BigDecimal eligibleSubtotal) { }

    /** Một dòng trong danh sách voucher ở trang thanh toán: dùng được hay chưa, giảm bao nhiêu, vì sao chưa. */
    public record AvailableVoucher(Voucher voucher, boolean eligible, BigDecimal discountAmount, String reason) { }

    /** Dữ liệu admin gửi lên khi tạo/sửa voucher (không có mã: hệ thống tự sinh). */
    public record VoucherForm(String title, String discountType, BigDecimal discountValue,
                              BigDecimal maxDiscountAmount, BigDecimal minOrderAmount,
                              LocalDateTime startAt, LocalDateTime endAt, Integer usageLimit, Boolean active,
                              Set<Long> productIds, Set<Long> categoryIds) { }

    private final VoucherRepository voucherRepository;
    private final OrderRepository orderRepository;

    public VoucherService(VoucherRepository voucherRepository, OrderRepository orderRepository) {
        this.voucherRepository = voucherRepository;
        this.orderRepository = orderRepository;
    }

    // ===================== Phía khách hàng =====================

    /**
     * Danh sách voucher hiển thị ở trang thanh toán. Chỉ gồm voucher đang trong thời gian áp dụng, còn lượt và
     * khách chưa dùng. Voucher dùng được xếp trước (giảm nhiều nhất lên đầu), voucher chưa đủ điều kiện hiện
     * kèm lý do (vd "Mua thêm ... để dùng") để khách biết cần làm gì.
     */
    @Transactional(readOnly = true)
    public List<AvailableVoucher> listAvailable(User user, List<CartItem> items) {
        return listAvailable(user, items, LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public List<AvailableVoucher> listAvailable(User user, List<CartItem> items, LocalDateTime now) {
        List<VoucherCalculator.Line> lines = toLines(items);
        List<AvailableVoucher> result = new ArrayList<>();
        for (Voucher voucher : voucherRepository.findAllByOrderByCreatedAtDesc()) {
            if (availabilityProblem(voucher, user, now) != null) continue; // không hiện voucher hết hạn/hết lượt/đã dùng
            Assessment assessment = assess(voucher, lines);
            result.add(new AvailableVoucher(voucher, assessment.reason() == null, assessment.discount(), assessment.reason()));
        }
        result.sort(Comparator.comparing(AvailableVoucher::eligible).reversed()
                .thenComparing(Comparator.comparing(AvailableVoucher::discountAmount).reversed()));
        return result;
    }

    /**
     * Dùng voucher khi đặt hàng: kiểm tra lại rồi trừ 1 lượt. Trả về null nếu khách không chọn voucher.
     * Phải gọi BÊN TRONG transaction đặt hàng: bước sau lỗi (vd hết hàng) thì lượt dùng này cũng rollback theo.
     */
    @Transactional
    public VoucherResult redeem(String code, User user, List<CartItem> items) {
        if (isBlank(code)) return null;
        VoucherResult result = evaluate(code, user, items, LocalDateTime.now());
        // Chốt lượt bằng UPDATE nguyên tử: kiểm tra ở evaluate() chỉ để báo lỗi thân thiện, còn việc chặn vượt
        // số lượng khi nhiều đơn cùng lúc là do câu UPDATE này.
        if (voucherRepository.incrementUsage(result.voucher().getId()) == 0) {
            throw new IllegalStateException("Voucher đã hết lượt sử dụng.");
        }
        return result;
    }

    /** Hoàn 1 lượt dùng (gọi khi đơn có voucher bị hủy). */
    @Transactional
    public void release(String code) {
        if (!isBlank(code)) voucherRepository.decrementUsage(code.trim().toUpperCase(Locale.ROOT));
    }

    /** Toàn bộ điều kiện của một voucher với giỏ hàng; tách tham số `now` để test thời gian mà không cần chờ. */
    @Transactional(readOnly = true)
    public VoucherResult evaluate(String code, User user, List<CartItem> items, LocalDateTime now) {
        Voucher voucher = voucherRepository.findByCode(isBlank(code) ? "" : code.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new IllegalStateException("Voucher không tồn tại hoặc đã ngừng áp dụng."));
        String problem = availabilityProblem(voucher, user, now);
        if (problem != null) throw new IllegalStateException(problem);

        Assessment assessment = assess(voucher, toLines(items));
        if (assessment.reason() != null) throw new IllegalStateException(assessment.reason());
        return new VoucherResult(voucher, assessment.discount(), assessment.eligibleSubtotal());
    }

    // ===================== Phía quản trị =====================

    @Transactional(readOnly = true)
    public List<Voucher> findAll() {
        return voucherRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public Voucher get(Long id) {
        return voucherRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy voucher."));
    }

    @Transactional
    public Voucher create(VoucherForm form) {
        Voucher voucher = new Voucher();
        apply(voucher, form);
        voucher.setCode(generateCode());
        return voucherRepository.save(voucher);
    }

    @Transactional
    public Voucher update(Long id, VoucherForm form) {
        Voucher voucher = get(id);
        apply(voucher, form);
        return voucherRepository.save(voucher);
    }

    /** Đơn cũ chỉ lưu chuỗi mã + số tiền đã giảm nên xóa voucher không ảnh hưởng đơn đã tạo. */
    @Transactional
    public void delete(Long id) {
        voucherRepository.delete(get(id));
    }

    public static String statusOf(Voucher v, LocalDateTime now) {
        if (!v.isActive()) return STATUS_DISABLED;
        if (v.getEndAt() != null && now.isAfter(v.getEndAt())) return STATUS_EXPIRED;
        if (v.getUsageLimit() != null && v.getUsedCount() >= v.getUsageLimit()) return STATUS_EXHAUSTED;
        if (v.getStartAt() != null && now.isBefore(v.getStartAt())) return STATUS_SCHEDULED;
        return STATUS_ACTIVE;
    }

    // ===================== Nội bộ =====================

    private record Assessment(BigDecimal eligibleSubtotal, BigDecimal discount, String reason) { }

    /** null = voucher đang dùng được với khách này; ngược lại trả về lý do (tiếng Việt). */
    private String availabilityProblem(Voucher voucher, User user, LocalDateTime now) {
        if (!voucher.isActive()) return "Voucher không tồn tại hoặc đã ngừng áp dụng.";
        if (voucher.getStartAt() != null && now.isBefore(voucher.getStartAt())) {
            return "Voucher chưa đến thời gian áp dụng (từ " + voucher.getStartAt().format(DATE_TIME) + ").";
        }
        if (voucher.getEndAt() != null && now.isAfter(voucher.getEndAt())) {
            return "Voucher đã hết hạn (đến " + voucher.getEndAt().format(DATE_TIME) + ").";
        }
        if (voucher.getUsageLimit() != null && voucher.getUsedCount() >= voucher.getUsageLimit()) {
            return "Voucher đã hết lượt sử dụng.";
        }
        if (user != null && orderRepository.countByUserAndVoucherCodeAndStatusNot(
                user, voucher.getCode(), OrderService.DA_HUY) > 0) {
            return "Bạn đã dùng voucher này rồi.";
        }
        return null;
    }

    /** Voucher có áp dụng được cho giỏ hàng này không (phạm vi sản phẩm/danh mục, đơn tối thiểu) và giảm bao nhiêu. */
    private Assessment assess(Voucher voucher, List<VoucherCalculator.Line> lines) {
        BigDecimal eligible = VoucherCalculator.eligibleSubtotal(voucher.getProductIds(), voucher.getCategoryIds(), lines);
        if (eligible.signum() <= 0) {
            return new Assessment(eligible, BigDecimal.ZERO, lines.isEmpty()
                    ? "Giỏ hàng đang trống."
                    : "Chỉ áp dụng cho một số sản phẩm nhất định, giỏ hàng chưa có sản phẩm phù hợp.");
        }
        BigDecimal min = voucher.getMinOrderAmount();
        if (min != null && eligible.compareTo(min) < 0) {
            return new Assessment(eligible, BigDecimal.ZERO, "Mua thêm " + money(min.subtract(eligible)) + " để dùng voucher này.");
        }
        BigDecimal discount = VoucherCalculator.discount(voucher.getDiscountType(), voucher.getDiscountValue(),
                voucher.getMaxDiscountAmount(), eligible);
        if (discount.signum() <= 0) {
            return new Assessment(eligible, BigDecimal.ZERO, "Voucher không tạo ra mức giảm cho đơn hàng này.");
        }
        return new Assessment(eligible, discount, null);
    }

    private void apply(Voucher v, VoucherForm f) {
        boolean isNew = v.getId() == null;
        if (f.title() == null || f.title().isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập tên voucher.");
        }
        String type = f.discountType();
        if (!VoucherCalculator.PERCENT.equals(type) && !VoucherCalculator.FIXED.equals(type)) {
            throw new IllegalArgumentException("Loại giảm giá phải là PERCENT hoặc FIXED.");
        }
        if (f.discountValue() == null || f.discountValue().signum() <= 0) {
            throw new IllegalArgumentException("Mức giảm phải lớn hơn 0.");
        }
        if (VoucherCalculator.PERCENT.equals(type) && f.discountValue().compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Giảm theo % không được vượt quá 100.");
        }
        if (f.maxDiscountAmount() != null && f.maxDiscountAmount().signum() < 0) {
            throw new IllegalArgumentException("Mức giảm tối đa không được âm.");
        }
        if (f.minOrderAmount() != null && f.minOrderAmount().signum() < 0) {
            throw new IllegalArgumentException("Giá trị đơn tối thiểu không được âm.");
        }
        if (f.startAt() != null && f.endAt() != null && !f.endAt().isAfter(f.startAt())) {
            throw new IllegalArgumentException("Thời gian kết thúc phải sau thời gian bắt đầu.");
        }
        if (f.usageLimit() != null && f.usageLimit() < 1) {
            throw new IllegalArgumentException("Số lượng voucher phải từ 1 trở lên.");
        }
        if (!isNew && f.usageLimit() != null && f.usageLimit() < v.getUsedCount()) {
            throw new IllegalArgumentException("Số lượng không được nhỏ hơn số lượt đã dùng (" + v.getUsedCount() + ").");
        }

        v.setDescription(f.title().trim());
        v.setDiscountType(type);
        v.setDiscountValue(f.discountValue());
        v.setMaxDiscountAmount(VoucherCalculator.PERCENT.equals(type) ? f.maxDiscountAmount() : null);
        v.setMinOrderAmount(f.minOrderAmount());
        v.setStartAt(f.startAt());
        v.setEndAt(f.endAt());
        v.setUsageLimit(f.usageLimit());
        v.setActive(f.active() == null || f.active());
        v.setProductIds(f.productIds() == null ? new HashSet<>() : new HashSet<>(f.productIds()));
        v.setCategoryIds(f.categoryIds() == null ? new HashSet<>() : new HashSet<>(f.categoryIds()));
    }

    /** Mã nội bộ ngẫu nhiên, bỏ các ký tự dễ nhầm (0/O, 1/I). Khách không nhìn thấy mã này. */
    private String generateCode() {
        for (int attempt = 0; attempt < 10; attempt++) {
            StringBuilder code = new StringBuilder("VC");
            for (int i = 0; i < 8; i++) code.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
            if (!voucherRepository.existsByCode(code.toString())) return code.toString();
        }
        throw new IllegalStateException("Không tạo được mã voucher, vui lòng thử lại.");
    }

    static List<VoucherCalculator.Line> toLines(List<CartItem> items) {
        List<VoucherCalculator.Line> lines = new ArrayList<>();
        if (items == null) return lines;
        for (CartItem item : items) {
            Product p = item.getProduct();
            Long categoryId = p.getCategory() != null ? p.getCategory().getId() : null;
            lines.add(new VoucherCalculator.Line(p.getId(), categoryId, p.getDiscountedPrice(), item.getQuantity()));
        }
        return lines;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static String money(BigDecimal amount) {
        return NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(amount) + " đ";
    }
}