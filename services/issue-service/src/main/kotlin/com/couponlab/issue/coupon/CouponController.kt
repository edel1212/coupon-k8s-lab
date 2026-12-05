package com.couponlab.issue.coupon

import java.net.InetAddress
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/coupons")
class CouponController(
	private val couponStock: CouponStock,
) {
	// k8s에서는 Pod 이름이 된다. 실험 2에서 어느 Pod가 응답했는지 구분하는 데 쓴다.
	private val pod: String = InetAddress.getLocalHost().hostName

	@PostMapping("/issue")
	fun issue(): CouponResponse = CouponResponse(remaining = couponStock.issue(), pod = pod)

	@GetMapping("/remaining")
	fun remaining(): CouponResponse = CouponResponse(remaining = couponStock.remaining(), pod = pod)

	@ExceptionHandler(SoldOutException::class)
	@ResponseStatus(HttpStatus.CONFLICT)
	fun soldOut(e: SoldOutException): ProblemDetail =
		ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.message ?: "sold out")
}

data class CouponResponse(
	val remaining: Int,
	val pod: String,
)
