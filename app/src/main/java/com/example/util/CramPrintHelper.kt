package com.example.util

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.text.TextUtils
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient

object CramPrintHelper {

    fun printCramSheet(
        context: Context,
        jobTitle: String,
        lessonSubtitle: String,
        sections: List<Pair<String, List<String>>>
    ) {
        val html = buildSafeHtml(jobTitle, lessonSubtitle, sections)
        val webView = WebView(context).apply {
            settings.javaScriptEnabled = false
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.setSupportZoom(false)
            settings.loadsImagesAutomatically = false
        }

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean = true

            override fun onPageFinished(view: WebView?, url: String?) {
                val activeView = view ?: return
                val printManager =
                    context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                if (printManager != null) {
                    val safeJobName = "Parsiban_${jobTitle.take(24)}"
                    val adapter = activeView.createPrintDocumentAdapter(safeJobName)
                    printManager.print(
                        safeJobName,
                        adapter,
                        PrintAttributes.Builder()
                            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                            .build()
                    )
                }
                activeView.post { activeView.destroy() }
            }
        }

        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    private fun buildSafeHtml(
        title: String,
        subtitle: String,
        sections: List<Pair<String, List<String>>>
    ): String {
        val escapedTitle = TextUtils.htmlEncode(title)
        val escapedSubtitle = TextUtils.htmlEncode(subtitle)
        val sectionsHtml = sections.joinToString("\n") { (heading, items) ->
            val escapedHeading = TextUtils.htmlEncode(heading)
            val itemsHtml = items.joinToString("\n") { item ->
                "<li>${TextUtils.htmlEncode(item)}</li>"
            }
            """
            <section class="card">
              <h2>$escapedHeading</h2>
              <ul>$itemsHtml</ul>
            </section>
            """.trimIndent()
        }

        return """
        <!DOCTYPE html>
        <html lang="fa" dir="rtl">
        <head>
          <meta charset="utf-8" />
          <style>
            body {
              font-family: sans-serif;
              direction: rtl;
              text-align: right;
              color: #241914;
              background: #FFFFFF;
              margin: 24px;
              line-height: 1.75;
            }
            header {
              border-bottom: 2px solid #5C3A21;
              padding-bottom: 12px;
              margin-bottom: 18px;
            }
            h1 {
              font-size: 20px;
              margin: 0 0 4px 0;
              color: #3B2313;
            }
            .subtitle {
              font-size: 13px;
              color: #6B4F3A;
              margin: 0;
            }
            .card {
              border: 1px solid #D9C8B8;
              border-radius: 8px;
              padding: 12px 16px;
              margin-bottom: 14px;
              page-break-inside: avoid;
            }
            h2 {
              font-size: 15px;
              color: #4A2C18;
              margin: 0 0 8px 0;
            }
            ul {
              margin: 0;
              padding-right: 20px;
            }
            li {
              margin-bottom: 6px;
              font-size: 13px;
            }
          </style>
        </head>
        <body>
          <header>
            <h1>جزوه شب آزمون — $escapedTitle</h1>
            <p class="subtitle">$escapedSubtitle</p>
          </header>
          $sectionsHtml
        </body>
        </html>
        """.trimIndent()
    }
}
