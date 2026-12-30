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
import tech.solutionarchitects.testapplication.databinding.ActivityProductCreativeBinding
import tech.solutionarchitects.testapplication.log

class ProductCreativeActivity : ToolbarActivity() {

    private lateinit var binding: ActivityProductCreativeBinding

    private lateinit var productCreative: ProductCreative

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductCreativeBinding.inflate(layoutInflater, null, false)

        productCreative = ProductCreative(
            query = ProductCreativeQuery(
                placementId = "PRODUCT_01",
                customParams = mapOf(
                    "object" to mapOf(
                        "id" to "ID00001",
                        "name" to "MyObjectName",
                    ),
                    "string" to "MyString",
                    "int" to 199,
                    "float" to 3.14,
                    "objectList" to listOf(
                        mapOf(
                            "property" to "item",
                            "value" to "lego bricks"
                        ),
                        mapOf(
                            "property" to "amount",
                            "value" to 3001
                        ),
                        mapOf(
                            "property" to "price",
                            "value" to 12.99
                        ),
                    ),
                    "integerList" to listOf(11, 12, -13, -14),
                    "nonTypicalList" to listOf("some string", 3.14, 199),
                    "emptyList" to emptyList<Int>(),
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
                    "trackingId: ${trackingId}\ncreativeId: ${creativeId}\n${entity}".also {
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

        binding.getProductCreativeButton.setOnClickListener {
            productCreative.load()
        }

        setContentView(binding.root)
    }
}
