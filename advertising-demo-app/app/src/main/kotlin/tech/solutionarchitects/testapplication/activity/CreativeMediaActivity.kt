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

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import tech.solutionarchitects.advertisingsdk.creative.presentation.CreativeEventListener
import tech.solutionarchitects.advertisingsdk.creative.domain.model.Size
import tech.solutionarchitects.advertisingsdk.creative.presentation.Creative
import tech.solutionarchitects.advertisingsdk.creative.domain.model.CreativeQuery
import tech.solutionarchitects.advertisingsdk.creative.presentation.CreativeView
import tech.solutionarchitects.testapplication.ToolbarActivity
import tech.solutionarchitects.testapplication.databinding.ActivityCreativeMediaBinding
import tech.solutionarchitects.testapplication.hideMessage
import tech.solutionarchitects.testapplication.log
import tech.solutionarchitects.testapplication.showMessage

class CreativeMediaActivity : ToolbarActivity() {

    private lateinit var binding: ActivityCreativeMediaBinding

    private lateinit var errorLabel: TextView

    private lateinit var creative: Creative

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        errorLabel = TextView(this)

        binding = ActivityCreativeMediaBinding.inflate(layoutInflater)

        binding.vastInlineSimpleButton.setOnClickListener {
            load(placementId = "VAST_Inline_Simple")
        }
        binding.vastWrapperSimpleButton.setOnClickListener {
            load(placementId = "VAST_Wrapper_Simple")
        }
        binding.vastWrapperCompoundButton.setOnClickListener {
            load(placementId = "VAST_Wrapper_Compound")
        }
        binding.vastWrapperChainLess5Button.setOnClickListener {
            load(placementId = "VAST_Wrapper_Chain_Less_5")
        }
        binding.vastWrapperChainGreater5Button.setOnClickListener {
            load(placementId = "VAST_Wrapper_Chain_Greater_5")
        }
        binding.vastWrapperChainLoopButton.setOnClickListener {
            load(placementId = "VAST_Wrapper_Chain_Loop")
        }

        creative = Creative(
            lifecycle = lifecycle,
            creativeView = binding.creativeView,
            listener = object : CreativeEventListener {
                override fun onLoadDataSuccess(creativeView: CreativeView) {
                    val placementId = creativeView.query?.placementId
                    log(Log.DEBUG, "onLoadDataSuccess[${placementId}]")

                    hideMessage(errorLabel)
                }

                override fun onLoadDataFail(creativeView: CreativeView, throwable: Throwable?) {
                    val placementId = creativeView.query?.placementId
                    val msg = "onLoadDataFail[${placementId}]: ${throwable?.message}"
                    log(Log.ERROR, msg)

                    showMessage(msg, errorLabel, creativeView, Color.RED)
                }

                override fun onLoadContentSuccess(creativeView: CreativeView, ext: Map<String, Any>) {
                    val placementId = creativeView.query?.placementId
                    val trackingId = ext["trackingId"] as? String ?: ""
                    val creativeId = ext["creativeId"] as? String ?: ""
                    log(Log.DEBUG, "onLoadContentSuccess[placementId: ${placementId}, trackingId: ${trackingId}, creativeId: ${creativeId}]")

                    hideMessage(errorLabel)
                }

                override fun onLoadContentFail(creativeView: CreativeView, throwable: Throwable?) {
                    val placementId = creativeView.query?.placementId
                    val msg = "onLoadContentFail[${placementId}]: ${throwable?.message}"
                    log(Log.ERROR, msg)

                    showMessage(msg, errorLabel, creativeView, Color.RED)
                }

                override fun onNoAdContent(creativeView: CreativeView) {
                    val placementId = creativeView.query?.placementId
                    val msg = "onNoAdContent[${placementId}]"
                    log(Log.WARN, msg)

                    showMessage(msg, errorLabel, creativeView, Color.RED)
                }

                override fun onClose(creativeView: CreativeView) {
                    val placementId = creativeView.query?.placementId
                    log(Log.DEBUG, "onClose[${placementId}]")

                    hideMessage(errorLabel)
                }
            }
        )

        setContentView(binding.root)

        load(placementId = "VAST_Inline_Simple")
    }

    private fun load(placementId: String) {
        binding.vastLabelTextView.text = placementId

        binding.creativeView.query = CreativeQuery(
            placementId = placementId,
            sizes = listOf(Size(width = 260, height = 106)),
            floorPrice = 1.99,
            currency = "USD",
        )

        creative.load()
    }
}
