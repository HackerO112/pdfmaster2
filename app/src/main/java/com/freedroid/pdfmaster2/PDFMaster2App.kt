package com.freedroid.pdfmaster2

import android.app.Application
import com.freedroid.pdfmaster2.data.db.AppDatabase
import com.freedroid.pdfmaster2.data.prefs.PreferencesManager
import com.freedroid.pdfmaster2.data.repository.PdfDocumentRepository
import com.freedroid.pdfmaster2.data.repository.PdfToolkitRepository

class PDFMaster2App : Application() {

    lateinit var database: AppDatabase
        private set

    lateinit var preferencesManager: PreferencesManager
        private set

    lateinit var documentRepository: PdfDocumentRepository
        private set

    lateinit var toolkitRepository: PdfToolkitRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        preferencesManager = PreferencesManager(this)
        documentRepository = PdfDocumentRepository(
            context = this,
            historyDao = database.documentHistoryDao(),
            bookmarkDao = database.bookmarkDao()
        )
        toolkitRepository = PdfToolkitRepository(this)
    }
}
