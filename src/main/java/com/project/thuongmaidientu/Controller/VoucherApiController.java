package com.project.thuongmaidientu.Controller;

import com.project.thuongmaidientu.Model.CartItem;
import com.project.thuongmaidientu.Model.User;
import com.project.thuongmaidientu.Model.Voucher;
import com.project.thuongmaidientu.Service.CartService;
import com.project.thuongmaidientu.Service.VoucherService;
import com.project.thuongmaidientu.Service.VoucherService.AvailableVoucher;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Phía khách hàng: danh sách voucher có thể chọn ở trang thanh toán (kiểu Shopee, không nhập mã).
 * Cố ý KHÔNG đặt dưới /api/checkout vì api/client.js coi mọi request ghi tới /api/checkout là "đã đặt hàng"
 * và đặt lại số lượng giỏ về 0. Đây là GET nên chỉ đọc, không trừ lượt dùng; lượt chỉ bị trừ khi đặt hàng.
 */
@RestController
@RequestMapping("/api/vouchers")
public class VoucherApiController {

    private final VoucherService voucherService;
    private final CartService cartService;

    public VoucherApiController(VoucherService voucherService, CartService cartService) {
        this.voucherService = voucherService;
        this.cartService = cartService;
    }

    @GetMapping("/available")
    public List<VoucherOption> available(HttpSession session) {
        User user = currentUser(session);
        List<CartItem> items = cartService.getItems(session);
        return voucherService.listAvailable(user, items).stream().map(VoucherApiController::toOption).toList();
    }

    private static VoucherOption toOption(AvailableVoucher option) {
        Voucher v = option.voucher();
        return new VoucherOption(v.getCode(), v.getDescription(), v.getDiscountType(), v.getDiscountValue(),
                v.getMaxDiscountAmount(), v.getMinOrderAmount(), v.getEndAt(),
                option.eligible(), option.discountAmount(), option.reason());
    }

    private User currentUser(HttpSession session) {
        Object user = session.getAttribute("currentUser");
        if (user instanceof User currentUser) return currentUser;
        Object legacy = session.getAttribute("loggedUser");
        return legacy instanceof User loggedUser ? loggedUser : null;
    }

    /** `code` chỉ để giao diện gửi lại khi đặt hàng; khách không nhìn thấy. */
    public record VoucherOption(String code, String title, String discountType, BigDecimal discountValue,
                                BigDecimal maxDiscountAmount, BigDecimal minOrderAmount, LocalDateTime endAt,
                                boolean eligible, BigDecimal discountAmount, String reason) { }
}