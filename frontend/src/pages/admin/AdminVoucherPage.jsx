import { useEffect, useMemo, useState } from 'react';
import AdminFrame from '../../components/admin/AdminFrame.jsx';
import { apiRequest } from '../../api/client.js';
import { money } from '../../utils/format.js';
import { useAdminData } from '../../hooks/useAdminData.js';
import '../../styles/voucher.css';

const STATUS_LABEL = {
    ACTIVE: 'Đang áp dụng',
    SCHEDULED: 'Chưa bắt đầu',
    EXPIRED: 'Hết hạn',
    EXHAUSTED: 'Hết lượt',
    DISABLED: 'Đã tắt',
};

const emptyVoucher = {
    title: '', discountType: 'PERCENT', discountValue: '', maxDiscountAmount: '', minOrderAmount: '',
    startAt: '', endAt: '', usageLimit: '', active: true, productIds: [], categoryIds: [],
};

function toInputDateTime(value) {
    return value ? value.slice(0, 16) : '';
}
function formatDateTime(value) {
    return value ? new Date(value).toLocaleString('vi-VN') : 'Không giới hạn';
}
function numberOrNull(value) {
    return value === '' || value === null || value === undefined ? null : Number(value);
}
function describeDiscount(voucher) {
    if (voucher.discountType === 'PERCENT') {
        const cap = voucher.maxDiscountAmount ? ` (tối đa ${money.format(voucher.maxDiscountAmount)})` : '';
        return `${Number(voucher.discountValue)}%${cap}`;
    }
    return money.format(voucher.discountValue);
}

function AdminVoucherPage({ path }) {
    const vouchers = useAdminData('/api/admin/vouchers');
    const products = useAdminData('/api/admin/products');
    const categories = useAdminData('/api/admin/categories');
    const [message, setMessage] = useState('');
    const [formError, setFormError] = useState('');
    const [form, setForm] = useState(emptyVoucher);
    const [productFilter, setProductFilter] = useState('');
    const editId = Number(path.match(/^\/admin\/vouchers\/(\d+)\/edit$/)?.[1]) || null;
    const isFormPage = path.endsWith('/new') || editId !== null;
    const productNames = useMemo(() => new Map((products.data || []).map((item) => [item.id, item.name])), [products.data]);
    const categoryNames = useMemo(() => new Map((categories.data || []).map((item) => [item.id, item.name])), [categories.data]);

    useEffect(() => {
        setFormError('');
        if (editId === null) {
            setForm(emptyVoucher);
            return;
        }
        const voucher = vouchers.data?.find((item) => item.id === editId);
        if (voucher) {
            setForm({
                title: voucher.title || '', discountType: voucher.discountType,
                discountValue: voucher.discountValue ?? '', maxDiscountAmount: voucher.maxDiscountAmount ?? '',
                minOrderAmount: voucher.minOrderAmount ?? '', startAt: toInputDateTime(voucher.startAt),
                endAt: toInputDateTime(voucher.endAt), usageLimit: voucher.usageLimit ?? '',
                active: voucher.active,
                productIds: voucher.productIds || [], categoryIds: voucher.categoryIds || [],
            });
        }
    }, [editId, vouchers.data]);

    function setField(name, value) {
        setForm((current) => ({ ...current, [name]: value }));
    }
    function toggleId(name, id) {
        setForm((current) => {
            const has = current[name].includes(id);
            return { ...current, [name]: has ? current[name].filter((item) => item !== id) : [...current[name], id] };
        });
    }

    async function save(event) {
        event.preventDefault();
        setFormError('');
        const payload = {
            title: form.title.trim(),
            discountType: form.discountType,
            discountValue: numberOrNull(form.discountValue),
            maxDiscountAmount: form.discountType === 'PERCENT' ? numberOrNull(form.maxDiscountAmount) : null,
            minOrderAmount: numberOrNull(form.minOrderAmount),
            startAt: form.startAt || null,
            endAt: form.endAt || null,
            usageLimit: numberOrNull(form.usageLimit),
            active: form.active,
            productIds: form.productIds,
            categoryIds: form.categoryIds,
        };
        try {
            await apiRequest(`/api/admin/vouchers${editId ? `/${editId}` : ''}`, { method: editId ? 'PUT' : 'POST', body: JSON.stringify(payload) });
            setMessage(editId ? 'Đã cập nhật voucher.' : 'Đã tạo voucher.');
            window.location.hash = '/admin/vouchers';
            vouchers.reload();
        }
        catch (reason) {
            setFormError(reason instanceof Error ? reason.message : 'Không thể lưu voucher.');
        }
    }

    async function remove(voucher) {
        if (!window.confirm(`Xóa voucher "${voucher.title}"? Các đơn đã dùng voucher này vẫn giữ nguyên số tiền đã giảm.`))
            return;
        try {
            await apiRequest(`/api/admin/vouchers/${voucher.id}`, { method: 'DELETE' });
            setMessage(`Đã xóa voucher "${voucher.title}".`);
            vouchers.reload();
        }
        catch (reason) {
            setMessage(reason instanceof Error ? reason.message : 'Không thể xóa voucher.');
        }
    }

    function describeScope(voucher) {
        const parts = [];
        if (voucher.productIds?.length)
            parts.push(`${voucher.productIds.length} sản phẩm: ${voucher.productIds.map((id) => productNames.get(id) || `#${id}`).slice(0, 3).join(', ')}${voucher.productIds.length > 3 ? '…' : ''}`);
        if (voucher.categoryIds?.length)
            parts.push(`${voucher.categoryIds.length} danh mục: ${voucher.categoryIds.map((id) => categoryNames.get(id) || `#${id}`).slice(0, 3).join(', ')}${voucher.categoryIds.length > 3 ? '…' : ''}`);
        return parts.length ? parts.join(' · ') : 'Toàn bộ đơn hàng';
    }

    const visibleProducts = (products.data || []).filter((item) => item.name.toLowerCase().includes(productFilter.trim().toLowerCase()));
    const notFound = editId && !vouchers.data?.some((item) => item.id === editId) && !vouchers.loading;

    return <AdminFrame title="Mã giảm giá" error={vouchers.error}>
    {message && <p className="admin-feedback" role="status">{message}</p>}
    {isFormPage ? <>
      <a className="text-link admin-back-link" href="/#/admin/vouchers"><i className="ti ti-arrow-left" aria-hidden="true"/> Quay lại danh sách voucher</a>
      <section className="admin-panel">
        <h2>{editId ? 'Sửa voucher' : 'Thêm voucher mới'}</h2>
        {editId && vouchers.loading && <p>Đang tải voucher...</p>}
        {notFound && <p className="notice error">Không tìm thấy voucher.</p>}
        {formError && <p className="notice error" role="alert">{formError}</p>}
        {(!editId || vouchers.data?.some((item) => item.id === editId)) && <form key={editId ?? 'new'} className="voucher-form-grid" onSubmit={save}>
          <label className="full">Tên voucher<input value={form.title} onChange={(event) => setField('title', event.target.value)} placeholder="VD: Giảm 10% đồ gia dụng dịp Tết" maxLength={150} required/><span className="voucher-hint">Khách sẽ thấy tên này trong danh sách voucher ở trang thanh toán và chạm để áp dụng.</span></label>
          <label>Loại giảm giá<select value={form.discountType} onChange={(event) => setField('discountType', event.target.value)}><option value="PERCENT">Giảm theo %</option><option value="FIXED">Giảm số tiền cố định</option></select></label>
          <label>{form.discountType === 'PERCENT' ? 'Mức giảm (%)' : 'Số tiền giảm (đ)'}<input type="number" min="1" max={form.discountType === 'PERCENT' ? 100 : undefined} step="any" value={form.discountValue} onChange={(event) => setField('discountValue', event.target.value)} required/></label>
          {form.discountType === 'PERCENT' && <label>Giảm tối đa (đ)<input type="number" min="0" value={form.maxDiscountAmount} onChange={(event) => setField('maxDiscountAmount', event.target.value)} placeholder="Để trống = không giới hạn"/></label>}
          <label>Đơn tối thiểu (đ)<input type="number" min="0" value={form.minOrderAmount} onChange={(event) => setField('minOrderAmount', event.target.value)} placeholder="Để trống = không yêu cầu"/><span className="voucher-hint">Tính trên các sản phẩm được áp dụng.</span></label>
          <label>Bắt đầu từ<input type="datetime-local" value={form.startAt} onChange={(event) => setField('startAt', event.target.value)}/><span className="voucher-hint">Để trống = áp dụng ngay.</span></label>
          <label>Kết thúc lúc<input type="datetime-local" value={form.endAt} onChange={(event) => setField('endAt', event.target.value)}/><span className="voucher-hint">Để trống = không hết hạn.</span></label>
          <label>Số lượng voucher<input type="number" min="1" value={form.usageLimit} onChange={(event) => setField('usageLimit', event.target.value)} placeholder="Để trống = không giới hạn"/><span className="voucher-hint">Mỗi khách chỉ dùng được mỗi voucher 1 lần.</span></label>
          <div className="full voucher-scope">
            <strong>Phạm vi áp dụng</strong>
            <span className="voucher-hint">Không chọn gì = áp dụng cho toàn bộ đơn hàng. Chọn sản phẩm và/hoặc danh mục = chỉ giảm trên các sản phẩm thuộc danh sách đó.</span>
          </div>
          <div className="voucher-scope"><strong>Danh mục</strong><div className="voucher-scope-list">{categories.data?.length ? categories.data.map((item) => <label key={item.id}><input type="checkbox" checked={form.categoryIds.includes(item.id)} onChange={() => toggleId('categoryIds', item.id)}/>{item.name}</label>) : <span className="voucher-hint">Chưa có danh mục.</span>}</div></div>
          <div className="voucher-scope"><strong>Sản phẩm ({form.productIds.length} đã chọn)</strong><input type="search" value={productFilter} onChange={(event) => setProductFilter(event.target.value)} placeholder="Tìm sản phẩm..."/><div className="voucher-scope-list">{visibleProducts.length ? visibleProducts.map((item) => <label key={item.id}><input type="checkbox" checked={form.productIds.includes(item.id)} onChange={() => toggleId('productIds', item.id)}/>{item.name}</label>) : <span className="voucher-hint">Không có sản phẩm phù hợp.</span>}</div></div>
          <label className="full check-inline"><input type="checkbox" checked={form.active} onChange={(event) => setField('active', event.target.checked)}/> Cho phép sử dụng voucher này</label>
          <div className="full"><button className="primary-link" type="submit">{editId ? 'Lưu thay đổi' : 'Tạo voucher'}</button></div>
        </form>}
      </section>
    </> : <>
      <section className="admin-panel banner-list-toolbar"><span>Khách chọn voucher ở trang thanh toán, không cần nhập mã. Có thể giới hạn thời gian, số lượng và chỉ áp dụng cho sản phẩm/danh mục nhất định.</span><a className="primary-link" href="/#/admin/vouchers/new"><i className="ti ti-plus" aria-hidden="true"/> Thêm voucher</a></section>
      {vouchers.data?.length === 0 && <section className="admin-panel"><p className="empty-note">Chưa có voucher nào.</p></section>}
      {vouchers.data?.length > 0 && <section className="admin-panel"><div className="admin-table-wrap"><table className="admin-table"><thead><tr><th>Voucher</th><th>Mức giảm</th><th>Phạm vi</th><th>Thời gian</th><th>Lượt dùng</th><th>Trạng thái</th><th/></tr></thead><tbody>{vouchers.data.map((item) => <tr key={item.id}>
        <td><strong>{item.title}</strong></td>
        <td>{describeDiscount(item)}{item.minOrderAmount ? <><br/><small>Đơn từ {money.format(item.minOrderAmount)}</small></> : null}</td>
        <td>{describeScope(item)}</td>
        <td><small>Từ: {formatDateTime(item.startAt)}<br/>Đến: {formatDateTime(item.endAt)}</small></td>
        <td>{item.usedCount}{item.usageLimit ? ` / ${item.usageLimit}` : ' / ∞'}</td>
        <td><span className={`voucher-badge ${item.status}`}>{STATUS_LABEL[item.status] || item.status}</span></td>
        <td><div className="row-actions"><a href={`/#/admin/vouchers/${item.id}/edit`}>Sửa</a><button onClick={() => remove(item)} title="Xóa">Xóa</button></div></td>
      </tr>)}</tbody></table></div></section>}
    </>}
  </AdminFrame>;
}

export default AdminVoucherPage;