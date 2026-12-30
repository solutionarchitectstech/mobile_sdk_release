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
import tech.solutionarchitects.advertisingsdk.product.presentation.ProductCreative
import tech.solutionarchitects.advertisingsdk.product.domain.model.ProductCreativeEntity
import tech.solutionarchitects.advertisingsdk.product.presentation.ProductCreativeEventListener
import tech.solutionarchitects.advertisingsdk.product.domain.model.ProductCreativeQuery
import tech.solutionarchitects.testapplication.ToolbarActivity
import tech.solutionarchitects.testapplication.databinding.ActivityMultipleProductCreativesBinding
import tech.solutionarchitects.testapplication.log

class MultipleProductCreativesActivity : ToolbarActivity() {

    private lateinit var binding: ActivityMultipleProductCreativesBinding

    private lateinit var productCreative: ProductCreative

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMultipleProductCreativesBinding.inflate(layoutInflater, null, false)

        productCreative = ProductCreative(
            queries = listOf(
                ProductCreativeQuery(
                    placementId = "PRODUCT_01",
                    customParams = mapOf("SOME_CUSTOM_KEY" to "SOME_CUSTOM_VALUE"),
                ),
                ProductCreativeQuery(
                    placementId = "PRODUCT_02",
                    customParams = mapOf("SOME_CUSTOM_KEY" to "SOME_CUSTOM_VALUE"),
                )
            ),
            listener = object : ProductCreativeEventListener {
                override fun onLoadDataSuccess() {
                    log(Log.DEBUG, "onLoadDataSuccess")
                }

                override fun onLoadDataFail(throwable: Throwable) {
                    log(Log.ERROR, "onLoadDataFail: ${throwable.message}")
                }

                override fun onLoadContentSuccess(entity: ProductCreativeEntity, ext: Map<String, Any>) {
                    val trackingId = ext["trackingId"] as? String ?: ""
                    val creativeId = ext["creativeId"] as? String ?: ""
                    "${binding.productCreativeResultTextView.text}\n\ntrackingId: ${trackingId}\ncreativeId: ${creativeId}\n${entity}".also {
                        binding.productCreativeResultTextView.text = it
                    }
                }

                override fun onLoadContentFail(query: ProductCreativeQuery, throwable: Throwable?) {
                    log(Log.ERROR, "onLoadContentFail[${query.placementId}]: ${throwable?.message}")
                }

                override fun onNoAdContent(query: ProductCreativeQuery) {
                    log(Log.WARN, "onNoAdContent[${query.placementId}]")
                }
            }
        )

        binding.getProductCreativesButton.setOnClickListener {
            binding.productCreativeResultTextView.text = ""
            productCreative.load()
        }

        setContentView(binding.root)
    }
}
