/*
 * Copyright © 2017-Present Gusev Andrew, Emelianov Andrew, Spinov Dmitry
 * [collectively referred to as the "Authors"]. All Rights Reserved.
 *
 * NOTICE: All information contained herein is, and remains, the property of the
 * Authors. The intellectual and technical concepts contained herein are
 * proprietary to the Authors and may be covered by domestic and foreign patents,
 * pending patents, and are protected by trade secret and copyright laws.
 *
 * Dissemination of this information or reproduction of this material is strictly
 * forbidden unless prior written permission is obtained from the Authors. Access
 * to the source code contained herein is hereby forbidden to anyone except
 * entities (including natural persons, corporate or unincorporated bodies, and
 * their respective representatives and successors) to whom the Authors have
 * granted express permission, and who have executed Confidentiality and
 * Non-disclosure Agreements explicitly covering such access.
 *
 * The copyright notice above does not evidence any actual or intended
 * publication or disclosure of this source code, which includes information that
 * is confidential and/or proprietary, and is a trade secret of the Authors.
 *
 * ANY REPRODUCTION, MODIFICATION, DISTRIBUTION, PUBLIC PERFORMANCE, OR PUBLIC
 * DISPLAY OF THIS SOURCE CODE WITHOUT THE EXPRESS WRITTEN CONSENT OF THE AUTHORS
 * IS STRICTLY PROHIBITED AND IN VIOLATION OF APPLICABLE LAWS AND INTERNATIONAL
 * TREATIES. THE RECEIPT OR POSSESSION OF THIS SOURCE CODE AND/OR RELATED
 * INFORMATION DOES NOT CONVEY OR IMPLY ANY RIGHTS TO REPRODUCE, DISCLOSE, OR
 * DISTRIBUTE ITS CONTENTS, OR TO MANUFACTURE, USE, OR SELL ANYTHING THAT IT MAY
 * DESCRIBE, IN WHOLE OR IN PART.
 */
package tech.solutionarchitects.testapplication.activity

import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import tech.solutionarchitects.advertisingsdk.TechAdvertising
import tech.solutionarchitects.advertisingsdk.creative.domain.model.CreativeQuery
import tech.solutionarchitects.advertisingsdk.creative.domain.model.Size
import tech.solutionarchitects.advertisingsdk.creative.presentation.Creative
import tech.solutionarchitects.advertisingsdk.creative.presentation.CreativeEventListener
import tech.solutionarchitects.advertisingsdk.creative.presentation.CreativeView
import tech.solutionarchitects.advertisingsdk.remoteconfig.domain.model.CoreDestination
import tech.solutionarchitects.advertisingsdk.remoteconfig.domain.model.InitConfig
import tech.solutionarchitects.testapplication.TechApp
import tech.solutionarchitects.testapplication.ToolbarActivity
import tech.solutionarchitects.testapplication.databinding.ActivityCreativeManualBinding
import tech.solutionarchitects.testapplication.log

class CreativeManualActivity : ToolbarActivity(), CreativeEventListener {
    private lateinit var binding: ActivityCreativeManualBinding
    private lateinit var creativeView: CreativeView
    private lateinit var creative: Creative

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreativeManualBinding.inflate(layoutInflater)

        binding.bannerUrlEditText.setText(TechApp.BANNER_URL)
        binding.userIdEditText.setText(TechAdvertising.uid)

        creativeView = binding.creativeView
        creativeView.scaleToFit = true
        creativeView.isScrollEnabled = false
        creative = Creative(
            lifecycle = lifecycle,
            creativeView = creativeView,
            listener = this
        )

        binding.getCreativeButton.setOnClickListener {
            initSdk()
            loadCreative()
        }

        setContentView(binding.root)
    }

    private fun initSdk() {
        val bannerUrl = binding.bannerUrlEditText.text.toString().trim()
        TechAdvertising.init(
            storeUrl = "YOUR_STORE_URL",
            initConfig = InitConfig(
                core = CoreDestination(
                    bannerUrl = bannerUrl,
                    productUrl = TechApp.PRODUCT_URL,
                ),
            ),
            debugMode = true,
            locationEnabled = false,
        )

        val userId = binding.userIdEditText.text.toString().trim()
        TechAdvertising.uid = userId.ifBlank { null }
    }

    private fun loadCreative() {
        showLoading()
        val placementId = binding.placementIdEditText.text.toString().trim()
        val width = binding.bannerWidthEditText.text.toString().trim().toIntOrNull()
        if (width == null) {
            hideLoading(errorMessage = "Width parameter is required")
            return
        }
        val height = binding.bannerHeightEditText.text.toString().trim().toIntOrNull()
        if (height == null) {
            hideLoading(errorMessage = "Height parameter is required")
            return
        }
        creativeView.query = CreativeQuery(
            placementId = placementId,
            sizes = listOf(Size(width = width, height = height))
        )
        creative.load()
    }

    private fun showLoading() {
        disableForm()
        creativeView.visibility = View.GONE
        binding.errorTextView.visibility = View.GONE
        binding.errorTextView.text = ""
        binding.loadingSpinner.visibility = View.VISIBLE
    }

    private fun hideLoading(errorMessage: String? = null) {
        binding.loadingSpinner.visibility = View.GONE
        if (errorMessage != null) {
            creativeView.visibility = View.GONE
            binding.errorTextView.text = errorMessage
            binding.errorTextView.visibility = View.VISIBLE
        } else {
            creativeView.visibility = View.VISIBLE
            binding.errorTextView.text = ""
            binding.errorTextView.visibility = View.GONE
        }
        enableForm()
    }

    private fun hideCreative() {
        creativeView.visibility = View.GONE
        binding.errorTextView.visibility = View.GONE
        binding.errorTextView.text = ""
        binding.loadingSpinner.visibility = View.GONE
        enableForm()
    }

    private fun enableForm() {
        binding.queryFormLayout.setChildrenEnabled(true)
    }

    private fun disableForm() {
        binding.queryFormLayout.setChildrenEnabled(false)
    }

    private fun ViewGroup.setChildrenEnabled(enabled: Boolean) {
        for (i in 0 until childCount) {
            getChildAt(i).apply {
                isEnabled = enabled
                if (this is ViewGroup) setChildrenEnabled(enabled)
            }
        }
    }

    // MARK: - CreativeEventListener

    override fun onLoadDataSuccess(creativeView: CreativeView) {
        val placementId = creativeView.query?.placementId
        log(Log.DEBUG, "onLoadDataSuccess[${placementId}]")
    }

    override fun onLoadDataFail(creativeView: CreativeView, throwable: Throwable?) {
        val placementId = creativeView.query?.placementId
        val msg = "onLoadDataFail[${placementId}]: ${throwable?.message}"
        log(Log.ERROR, msg)
        hideLoading(errorMessage = msg)
    }

    override fun onLoadContentSuccess(creativeView: CreativeView, ext: Map<String, Any>) {
        val placementId = creativeView.query?.placementId
        val trackingId = ext["trackingId"] as? String ?: ""
        val creativeId = ext["creativeId"] as? String ?: ""
        log(Log.DEBUG, "onLoadContentSuccess[placementId: ${placementId}, trackingId: ${trackingId}, creativeId: ${creativeId}]")
        hideLoading()
    }

    override fun onLoadContentFail(creativeView: CreativeView, throwable: Throwable?) {
        val placementId = creativeView.query?.placementId
        val msg = "onLoadContentFail[${placementId}]: ${throwable?.message}"
        log(Log.ERROR, msg)
        hideLoading(errorMessage = msg)
    }

    override fun onNoAdContent(creativeView: CreativeView) {
        val placementId = creativeView.query?.placementId
        val msg = "onNoAdContent[${placementId}]"
        log(Log.WARN, msg)
        hideLoading(errorMessage = msg)
    }

    override fun onClose(creativeView: CreativeView) {
        val placementId = creativeView.query?.placementId
        log(Log.DEBUG, "onClose[${placementId}]")
        hideCreative()
    }
}
