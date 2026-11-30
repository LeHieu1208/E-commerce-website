package com.project.thuongmaidientu.Controller;

import com.project.thuongmaidientu.Model.Voucher;
import com.project.thuongmaidientu.Service.VoucherService;
import com.project.thuongmaidientu.Service.VoucherService.VoucherForm;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Quản trị voucher. Đường dẫn /api/admin/** đã được SecurityConfig giới hạn cho ROLE_ADMIN.
 * Lỗi dữ liệu (IllegalArgumentException) được ApiExceptionHandler trả 400 kèm {"message": "..."}.
 */
@RestController
@RequestMapping("/api/admin/vouchers")
public class AdminVoucherApiController {

    private final VoucherService voucherService;

    public AdminVoucherApiController(VoucherService voucherService) {
        this.voucherService = voucherService;
    }

    @GetMapping
    public List<VoucherView> list() {
        LocalDateTime now = LocalDateTime.now();
        return voucherService.findAll().stream().map(v -> toView(v, now)).toList();
    }

    @GetMapping("/{id}")
    public VoucherView get(@PathVariable Long id) {
        return toView(voucherService.get(id), LocalDateTime.now());
    }

    @PostMapping
    public VoucherView create(@RequestBody VoucherForm form) {
        return toView(voucherService.create(form), LocalDateTime.now());
    }

    @PutMapping("/{id}")
    public VoucherView update(@PathVariable Long id, @RequestBody VoucherForm form) {
        return toView(voucherService.update(id, form), LocalDateTime.now());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        voucherService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private static VoucherView toView(Voucher v, LocalDateTime now) {
        return new VoucherView(v.getId(), v.getDescription(), v.getDiscountType(), v.getDiscountValue(),
                v.getMaxDiscountAmount(), v.getMinOrderAmount(), v.getStartAt(), v.getEndAt(), v.getUsageLimit(),
                v.getUsedCount(), v.isActive(), VoucherService.statusOf(v, now),
                Set.copyOf(v.getProductIds()), Set.copyOf(v.getCategoryIds()));
    }

    public record VoucherView(Long id, String title, String discountType, BigDecimal discountValue,
                              BigDecimal maxDiscountAmount, BigDecimal minOrderAmount,
                              LocalDateTime startAt, LocalDateTime endAt, Integer usageLimit, int usedCount,
                              boolean active, String status,
                              Set<Long> productIds, Set<Long> categoryIds) { }
}