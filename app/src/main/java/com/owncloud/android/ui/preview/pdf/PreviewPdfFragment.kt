/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2022 Álvaro Brey <alvaro@alvarobrey.com>
 * SPDX-FileCopyrightText: 2022 Nextcloud GmbH
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.owncloud.android.ui.preview.pdf

import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import androidx.pdf.PdfDocument
import androidx.pdf.PdfFeature
import androidx.pdf.viewer.fragment.PdfViewerFragment
import com.nextcloud.client.di.Injectable
import com.nextcloud.utils.MenuUtils
import com.nextcloud.utils.extensions.getParcelableArgument
import com.owncloud.android.R
import com.owncloud.android.datamodel.OCFile
import com.owncloud.android.lib.common.utils.Log_OC
import com.owncloud.android.ui.activity.FileDisplayActivity
import java.io.File

class PreviewPdfFragment :
    PdfViewerFragment(),
    Injectable {

    private lateinit var file: OCFile
    private var isSearchSupported = false

    companion object {
        private const val ARG_FILE = "FILE"

        @JvmStatic
        fun newInstance(file: OCFile): PreviewPdfFragment = PreviewPdfFragment().apply {
            arguments = Bundle().apply {
                putParcelable(ARG_FILE, file)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        file = requireArguments().getParcelableArgument(ARG_FILE, OCFile::class.java)!!
        setHasOptionsMenu(true)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        documentUri = Uri.fromFile(File(file.storagePath))
    }

    override fun onLoadDocumentSuccess(document: PdfDocument) {
        isSearchSupported = document.isFeatureSupported(PdfFeature.SEARCH)
        Log_OC.d(
            TAG,
            "PDF loaded: pages=${document.pageCount} search=$isSearchSupported " +
                "selection=${document.isFeatureSupported(PdfFeature.TEXT_SELECTION)}"
        )
        activity?.invalidateOptionsMenu()
    }

    override fun onLoadDocumentError(error: Throwable) {
        Log_OC.e(TAG, "Could not load PDF", error)
    }

    // Keeps the library's annotation button hidden: it hands the file to another app for editing.
    override fun onRequestImmersiveMode(enterImmersive: Boolean) = Unit

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        menu.add(Menu.NONE, R.id.pdf_search, Menu.NONE, R.string.actionbar_search)
            .setIcon(R.drawable.ic_search)
            .setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM)
    }

    override fun onPrepareOptionsMenu(menu: Menu) {
        super.onPrepareOptionsMenu(menu)
        MenuUtils.hideAll(menu)
        if (isSearchSupported) {
            MenuUtils.showMenuItem(menu.findItem(R.id.pdf_search))
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId != R.id.pdf_search) return super.onOptionsItemSelected(item)
        isTextSearchActive = true
        return true
    }

    override fun onResume() {
        super.onResume()
        val parent = activity
        if (parent is FileDisplayActivity) {
            parent.showSortListGroup(false)
            parent.updateActionBarTitleAndHomeButton(file)
        }
    }
}

private const val TAG = "PreviewPdfFragment"
