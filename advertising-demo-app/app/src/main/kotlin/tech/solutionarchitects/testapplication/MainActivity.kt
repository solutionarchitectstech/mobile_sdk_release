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
package tech.solutionarchitects.testapplication

import android.content.Intent
import android.os.Bundle
import tech.solutionarchitects.advertisingsdk.TechAdvertising
import tech.solutionarchitects.testapplication.activity.*
import tech.solutionarchitects.testapplication.databinding.ActivityMainBinding

class MainActivity : ToolbarActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        TechAdvertising.requestLocation(this)

        // SINGLE IMPRESSION

        binding.bannerManualButton.setOnClickListener {
            startActivity(Intent(this, CreativeManualActivity::class.java))
        }

        binding.bannerInLayoutButton.setOnClickListener {
            startActivity(Intent(this, CreativeInLayoutActivity::class.java))
        }

        binding.bannerProgrammaticallyButton.setOnClickListener {
            startActivity(Intent(this, CreativeProgrammaticallyActivity::class.java))
        }

        binding.bannerMediaButton.setOnClickListener {
            startActivity(Intent(this, CreativeMediaActivity::class.java))
        }

        binding.bannerFullscreenButton.setOnClickListener {
            startActivity(Intent(this, CreativeFullscreenActivity::class.java))
        }

        binding.bannerCollectionViewButton.setOnClickListener {
            startActivity(Intent(this, CreativeRecyclerViewActivity::class.java))
        }

        binding.productCreativeButton.setOnClickListener {
            startActivity(Intent(this, ProductCreativeActivity::class.java))
        }

        // MULTIPLE IMPRESSIONS

        binding.bannersButton.setOnClickListener {
            startActivity(Intent(this, MultipleCreativesActivity::class.java))
        }

        binding.productCreativesButton.setOnClickListener {
            startActivity(Intent(this, MultipleProductCreativesActivity::class.java))
        }
    }
}
