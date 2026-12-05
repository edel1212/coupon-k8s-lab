package com.couponlab.issue.coupon

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CouponStockTest {

	@Test
	fun `발급할 때마다 남은 수량이 하나씩 줄어든다`() {
		val stock = CouponStock(initialStock = 3)

		assertEquals(2, stock.issue())
		assertEquals(1, stock.issue())
		assertEquals(0, stock.issue())
		assertEquals(0, stock.remaining())
	}

	@Test
	fun `재고가 없으면 SoldOutException이 나고 수량은 음수가 되지 않는다`() {
		val stock = CouponStock(initialStock = 1)
		stock.issue()

		assertFailsWith<SoldOutException> { stock.issue() }
		assertEquals(0, stock.remaining())
	}
}
