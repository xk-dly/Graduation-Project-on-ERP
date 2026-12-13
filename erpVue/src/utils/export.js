export function exportCsv(filename, columns, rows) {
  const escape = (value) => {
    if (value === null || value === undefined) return ''
    const text = String(value).replace(/"/g, '""')
    return /[",\r\n]/.test(text) ? `"${text}"` : text
  }
  const header = columns.map((column) => escape(column.label)).join(',')
  const body = (rows || []).map((row) =>
    columns
      .map((column) => escape(column.value ? column.value(row) : row[column.prop]))
      .join(','),
  )
  const csv = '﻿' + [header, ...body].join('\r\n')
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(url)
}
