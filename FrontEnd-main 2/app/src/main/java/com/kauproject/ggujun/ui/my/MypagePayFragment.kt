package com.kauproject.ggujun.ui.my

import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.android.billingclient.api.*
import com.kauproject.ggujun.R
import com.kauproject.ggujun.data.service.UserApiService
import com.kauproject.ggujun.databinding.FragmentMypagePayBinding
import com.kauproject.ggujun.utils.BaseFragment
import com.kauproject.ggujun.utils.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MypagePayFragment : BaseFragment<FragmentMypagePayBinding>(
    FragmentMypagePayBinding::inflate
), PurchasesUpdatedListener {

    @Inject
    lateinit var userApiService: UserApiService

    private lateinit var billingClient: BillingClient
    private var selectedProductDetails: ProductDetails? = null
    private var selectedOfferToken: String? = null

    enum class PayOption {
        NONE, INAPP, KAKAO
    }

    private var selectedPayOption = PayOption.NONE

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.apply {
            showTitle("결제", isBackBtn = true)
            hideBottomBar()
        }

        initBillingClient()
        setupPayOptionButtons()

        binding.btnNext.setOnClickListener {
            Log.d("PayOption", "결제 버튼 클릭됨 - 선택된 결제 수단: $selectedPayOption")
            when (selectedPayOption) {
                PayOption.KAKAO -> requestKakaoPayReady()
                PayOption.INAPP -> launchBillingFlow()
                else -> Toast.makeText(requireContext(), "결제 수단을 선택해주세요", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupPayOptionButtons() {
        binding.ibtnGooglePay.setOnClickListener {
            selectedPayOption = PayOption.INAPP
            updatePayButtonUI()
        }

        binding.ibtnKakaoPay.setOnClickListener {
            selectedPayOption = PayOption.KAKAO
            updatePayButtonUI()
        }
    }

    private fun updatePayButtonUI() {

        when (selectedPayOption) {
            PayOption.INAPP -> {
                binding.ibtnGooglePay.setImageResource(R.drawable.btn_circle_checked)
                binding.ibtnKakaoPay.setImageResource(R.drawable.btn_circle_unchecked)
            }
            PayOption.KAKAO -> {
                binding.ibtnGooglePay.setImageResource(R.drawable.btn_circle_unchecked)
                binding.ibtnKakaoPay.setImageResource(R.drawable.btn_circle_checked)
            }
            PayOption.NONE -> {
                binding.ibtnGooglePay.setImageResource(R.drawable.btn_circle_unchecked)
                binding.ibtnKakaoPay.setImageResource(R.drawable.btn_circle_unchecked)
            }
        }

        val color = if (selectedPayOption != PayOption.NONE) {
            requireContext().getColor(R.color.Primary_Green_1)
        } else {
            requireContext().getColor(R.color.Gray2)
        }
        binding.btnNext.backgroundTintList = ColorStateList.valueOf(color)
    }

    private fun requestKakaoPayReady() {
        lifecycleScope.launch {
            val response = userApiService.payReady()
            if (response.isSuccessful) {
                val data = response.body()
                data?.let {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(it.next_redirect_app_url))
                    startActivity(intent)
                }
            } else {
                Toast.makeText(requireContext(), "카카오페이 결제 실패", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun initBillingClient() {
        billingClient = BillingClient.newBuilder(requireContext())
            .enablePendingPurchases()
            .setListener(this)
            .build()

        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    queryProductDetails()
                }
            }

            override fun onBillingServiceDisconnected() {
                Toast.makeText(requireContext(), "인앱 결제 실패", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun queryProductDetails() {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId("your_product_id_here") // Play Console에 등록한 상품 ID
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                )
            ).build()

        billingClient.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && productDetailsList.isNotEmpty()) {
                selectedProductDetails = productDetailsList[0]
                Log.d("PayOption", "상품 정보 조회 성공: ${selectedProductDetails?.productId}")
            } else {
                Log.d("PayOption", "상품 정보 조회 실패: ${billingResult.debugMessage}")
            }
        }
    }

    private fun launchBillingFlow() {
        val productDetails = selectedProductDetails ?: run {
            Toast.makeText(requireContext(), "상품 정보를 불러오지 못했습니다", Toast.LENGTH_SHORT).show()
            return
        }

        val productDetailsParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(productDetails)
            .build()

        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParams))
            .build()

        Log.d("PayOption", "인앱 결제 시작: ${productDetails.productId}")
        billingClient.launchBillingFlow(requireActivity(), billingFlowParams)
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: List<Purchase>?) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases?.forEach { purchase ->
                    if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                        // 서버에 영수증 검증 요청 (보안상 권장)
                        Log.d("PayOption", "결제 성공: ${purchase.orderId}")
                        Toast.makeText(requireContext(), "결제 성공!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                Log.d("PayOption", "결제 취소됨")
                Toast.makeText(requireContext(), "결제가 취소되었습니다", Toast.LENGTH_SHORT).show()
            }
            else -> {
                Log.d("PayOption", "결제 오류: ${billingResult.debugMessage}")
                Toast.makeText(requireContext(), "결제 오류: ${billingResult.debugMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        (activity as? MainActivity)?.apply {
            hideTitle()
            showBottomBar()
        }
    }
}