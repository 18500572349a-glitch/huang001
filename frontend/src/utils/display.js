const fallbackImage = '/uploads/ipad.png'

export function imageUrls(source) {
  const raw = Array.isArray(source)
    ? source
    : source?.imageUrls || source?.imageUrl || source?.productImage || source?.avatar || source

  if (Array.isArray(raw)) {
    return raw.map((url) => String(url || '').trim()).filter(Boolean)
  }

  if (typeof raw === 'string') {
    return raw.split(',').map((url) => url.trim()).filter(Boolean)
  }

  return []
}

export function imageUrl(source) {
  return imageUrls(source)[0] || fallbackImage
}

export function money(value) {
  return Number(value || 0).toFixed(2)
}

export function productStatus(status) {
  return { 0: '待审核', 1: '在售', 2: '已售出', 3: '已下架' }[status] || '未知'
}

export function conditionLabel(condition) {
  return { 1: '全新', 2: '几乎全新', 3: '有使用痕迹' }[condition] || '未填写'
}

export function tradeTypeLabel(tradeType) {
  return { 1: '面交', 2: '邮寄', 3: '均可' }[tradeType] || '未填写'
}

export function orderStatusText(status) {
  return { 0: '待付款', 1: '待发货', 2: '待收货', 3: '已完成', 4: '已取消' }[status] || '未知'
}

export function reportStatusText(status) {
  return { 0: '待处理', 1: '已处理', 2: '已驳回' }[status] || '未知'
}

export function categoryHint(name) {
  return {
    教材书籍: '课本、考研、资料',
    数码电子: '平板、键盘、耳机',
    服饰鞋包: '鞋服、背包、配饰',
    生活日用: '台灯、收纳、宿舍用品',
    运动户外: '球拍、护具、装备',
    乐器文具: '吉他、画材、文具',
    美妆护肤: '护肤、彩妆、小样',
    其他好物: '更多校园闲置'
  }[name] || '校园闲置好物'
}
