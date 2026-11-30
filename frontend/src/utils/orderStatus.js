export const statusLabels = {
    CHO_XAC_NHAN: 'Chờ xác nhận',
    CHO_THANH_TOAN: 'Chờ thanh toán',
    DA_THANH_TOAN: 'Đã thanh toán',
    DA_XAC_NHAN: 'Đã xác nhận',
    DANG_GIAO: 'Đang giao',
    HOAN_THANH: 'Hoàn thành',
    DA_HUY: 'Đã hủy',
};
export const statusList = Object.keys(statusLabels);

export const nextStatuses = {
    CHO_XAC_NHAN: ['DA_XAC_NHAN', 'DA_HUY'],
    CHO_THANH_TOAN: ['DA_THANH_TOAN', 'DA_HUY'],
    DA_THANH_TOAN: ['DA_XAC_NHAN', 'DA_HUY'],
    DA_XAC_NHAN: ['DANG_GIAO', 'DA_HUY'],
    DANG_GIAO: ['HOAN_THANH', 'DA_HUY'],
    HOAN_THANH: [],
    DA_HUY: [],
};

export function statusOptions(current) {
    return [current, ...(nextStatuses[current] ?? [])];
}
export function isFinalStatus(status) {
    return (nextStatuses[status] ?? []).length === 0;
}