package com.project.thuongmaidientu.Repository;

import com.project.thuongmaidientu.Model.Voucher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VoucherRepository extends JpaRepository<Voucher, Long> {

    Optional<Voucher> findByCode(String code);

    boolean existsByCode(String code);

    List<Voucher> findAllByOrderByCreatedAtDesc();

    /**
     * Tăng lượt dùng NGUYÊN TỬ ngay trong câu UPDATE: chỉ tăng được khi còn lượt. Nhờ vậy nhiều đơn dùng
     * cùng một voucher tại cùng thời điểm không thể vượt quá usageLimit (không cần đọc-rồi-ghi như kiểu cũ,
     * vốn gây đua dữ liệu giống lỗi bán vượt tồn kho). Trả về 0 dòng = voucher đã hết lượt.
     */
    @Modifying
    @Query("UPDATE Voucher v SET v.usedCount = v.usedCount + 1 "
            + "WHERE v.id = :id AND v.active = true AND (v.usageLimit IS NULL OR v.usedCount < v.usageLimit)")
    int incrementUsage(@Param("id") Long id);

    /** Hoàn lượt dùng khi đơn bị hủy. Không bao giờ để usedCount âm. */
    @Modifying
    @Query("UPDATE Voucher v SET v.usedCount = v.usedCount - 1 WHERE v.code = :code AND v.usedCount > 0")
    int decrementUsage(@Param("code") String code);
}