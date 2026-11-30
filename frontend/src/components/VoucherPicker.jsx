import { useEffect } from 'react';
import { money } from '../utils/format.js';
import '../styles/voucher.css';

function valueLabel(option) {
    return option.discountType === 'PERCENT'
        ? `${Number(option.discountValue)}%`
        : money.format(option.discountValue);
}
function formatDate(value) {
    return value ? new Date(value).toLocaleDateString('vi-VN') : '';
}

function VoucherCard({ option, selected, onSelect }) {
    return (<button type="button" className={`voucher-card${option.eligible ? '' : ' locked'}${selected ? ' selected' : ''}`} disabled={!option.eligible} onClick={() => onSelect(option)} aria-pressed={selected}>
      <span className="voucher-card-value"><small>Giảm</small><strong>{valueLabel(option)}</strong></span>
      <span className="voucher-card-body">
        <strong>{option.title}</strong>
        {option.minOrderAmount > 0 && <small>Đơn tối thiểu {money.format(option.minOrderAmount)}</small>}
        {option.discountType === 'PERCENT' && option.maxDiscountAmount > 0 && <small>Giảm tối đa {money.format(option.maxDiscountAmount)}</small>}
        {option.endAt && <small>HSD: {formatDate(option.endAt)}</small>}
        {option.eligible
            ? <em className="voucher-saving">Tiết kiệm {money.format(option.discountAmount)} cho đơn này</em>
            : <em className="voucher-reason">{option.reason}</em>}
      </span>
      <span className="voucher-card-check" aria-hidden="true">{selected ? '✓' : ''}</span>
    </button>);
}

/**
 * Danh sách voucher kiểu Shopee: khách chạm vào voucher để áp dụng, không phải nhập mã.
 * Voucher chưa đủ điều kiện vẫn hiện nhưng mờ đi, kèm lý do (vd "Mua thêm 50.000 đ để dùng voucher này").
 */
function VoucherPicker({ open, options, selectedCode, onSelect, onClose }) {
    useEffect(() => {
        if (!open) return undefined;
        function onKeyDown(event) {
            if (event.key === 'Escape') onClose();
        }
        document.addEventListener('keydown', onKeyDown);
        document.body.style.overflow = 'hidden';
        return () => {
            document.removeEventListener('keydown', onKeyDown);
            document.body.style.overflow = '';
        };
    }, [open, onClose]);
    if (!open) return null;
    const usable = options.filter((option) => option.eligible);
    const locked = options.filter((option) => !option.eligible);
    return (<div className="voucher-overlay" onMouseDown={(event) => { if (event.target === event.currentTarget) onClose(); }}>
      <div className="voucher-sheet" role="dialog" aria-modal="true" aria-label="Chọn voucher">
        <div className="voucher-sheet-head"><strong>Chọn voucher</strong><button type="button" onClick={onClose} aria-label="Đóng">×</button></div>
        <div className="voucher-sheet-body">
          {options.length === 0 && <p className="voucher-empty">Hiện chưa có voucher nào dành cho bạn.</p>}
          {usable.length > 0 && <h3>Có thể dùng ({usable.length})</h3>}
          {usable.map((option) => <VoucherCard key={option.code} option={option} selected={option.code === selectedCode} onSelect={onSelect}/>)}
          {locked.length > 0 && <h3>Chưa đủ điều kiện ({locked.length})</h3>}
          {locked.map((option) => <VoucherCard key={option.code} option={option} selected={false} onSelect={onSelect}/>)}
        </div>
      </div>
    </div>);
}

export default VoucherPicker;