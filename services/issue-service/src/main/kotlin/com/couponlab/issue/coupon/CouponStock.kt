package com.couponlab.issue.coupon

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

/**
 * 단계 01: 재고를 JVM 메모리에만 둔다.
 * Pod가 재시작되거나 여러 개가 되면 어떻게 되는지 실험하려고 일부러 이렇게 만든다.
 */
@Component
class CouponStock(
	@Value("\${coupon.initial-stock}") initialStock: Int,
) {
	private var stock: Int = initialStock

	/** 한 장 발급하고 남은 수량을 돌려준다. 재고가 없으면 SoldOutException. */
	@Synchronized
	fun issue(): Int {
		if(stock == 0) throw SoldOutException();
		stock -= 1
		return stock
    }

	@Synchronized
	fun remaining(): Int = stock
}

class SoldOutException : RuntimeException("쿠폰이 모두 소진되었습니다")
