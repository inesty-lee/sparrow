import http from "@/utils/request"
import product from './product'
import order from './order'
import stock from './stock'
import category from './category'

export default {
	product,
	order,
	stock,
	category,
	barcode: {
		scan: {
			url: '/wms/barcode/scan',
			name: "条码扫描",
			get: async function(barcode) {
				return await http.get(this.url, { barcode });
			}
		}
	}
}
