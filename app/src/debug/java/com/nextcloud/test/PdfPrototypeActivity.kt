/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.nextcloud.test

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.owncloud.android.datamodel.OCFile
import com.owncloud.android.ui.preview.pdf.PreviewPdfFragment
import java.io.File

/** Prototype only: opens files/sample.pdf in the preview without needing a server account. */
class PdfPrototypeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) return
        val file = OCFile("/sample.pdf").apply {
            storagePath = File(getExternalFilesDir(null), "sample.pdf").absolutePath
        }
        supportFragmentManager.beginTransaction()
            .replace(android.R.id.content, PreviewPdfFragment.newInstance(file))
            .commit()
    }
}
