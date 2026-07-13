package com.example.models

import org.json.JSONArray
import org.json.JSONObject

// ==========================================
// 1. PDF / IMAGE EDITABLE CANVAS MODELS
// ==========================================

data class EditableTextBlock(
    val id: String,
    var text: String,
    var x: Float,
    var y: Float,
    var fontSize: Float = 16f,
    var isBold: Boolean = false,
    var colorHex: String = "#000000"
) {
    fun toJsonObject(): JSONObject = JSONObject().apply {
        put("id", id)
        put("text", text)
        put("x", x.toDouble())
        put("y", y.toDouble())
        put("fontSize", fontSize.toDouble())
        put("isBold", isBold)
        put("colorHex", colorHex)
    }

    companion object {
        fun fromJsonObject(obj: JSONObject): EditableTextBlock {
            return EditableTextBlock(
                id = obj.getString("id"),
                text = obj.getString("text"),
                x = obj.getDouble("x").toFloat(),
                y = obj.getDouble("y").toFloat(),
                fontSize = obj.optDouble("fontSize", 16.0).toFloat(),
                isBold = obj.optBoolean("isBold", false),
                colorHex = obj.optString("colorHex", "#000000")
            )
        }
    }
}

data class EditableImageBlock(
    val id: String,
    var x: Float,
    var y: Float,
    var width: Float = 120f,
    var height: Float = 120f,
    var filterType: String = "NORMAL",
    var imagePath: String? = null
) {
    fun toJsonObject(): JSONObject = JSONObject().apply {
        put("id", id)
        put("x", x.toDouble())
        put("y", y.toDouble())
        put("width", width.toDouble())
        put("height", height.toDouble())
        put("filterType", filterType)
        put("imagePath", imagePath ?: "")
    }

    companion object {
        fun fromJsonObject(obj: JSONObject): EditableImageBlock {
            return EditableImageBlock(
                id = obj.getString("id"),
                x = obj.getDouble("x").toFloat(),
                y = obj.getDouble("y").toFloat(),
                width = obj.optDouble("width", 120.0).toFloat(),
                height = obj.optDouble("height", 120.0).toFloat(),
                filterType = obj.optString("filterType", "NORMAL"),
                imagePath = obj.optString("imagePath", "").takeIf { it.isNotEmpty() }
            )
        }
    }
}

data class PdfPageData(
    val pageNumber: Int,
    val textBlocks: MutableList<EditableTextBlock> = mutableListOf(),
    val imageBlocks: MutableList<EditableImageBlock> = mutableListOf(),
    var filterType: String = "NONE" // "NONE", "B&W", "GRAYSCALE", "BOOST", "SEPIA", "RETRO"
) {
    fun toJsonObject(): JSONObject = JSONObject().apply {
        put("pageNumber", pageNumber)
        put("filterType", filterType)
        
        val textArray = JSONArray()
        textBlocks.forEach { textArray.put(it.toJsonObject()) }
        put("textBlocks", textArray)

        val imgArray = JSONArray()
        imageBlocks.forEach { imgArray.put(it.toJsonObject()) }
        put("imageBlocks", imgArray)
    }

    companion object {
        fun fromJsonObject(obj: JSONObject): PdfPageData {
            val page = PdfPageData(
                pageNumber = obj.getInt("pageNumber"),
                filterType = obj.optString("filterType", "NONE")
            )
            
            val textArray = obj.optJSONArray("textBlocks")
            if (textArray != null) {
                for (i in 0 until textArray.length()) {
                    page.textBlocks.add(EditableTextBlock.fromJsonObject(textArray.getJSONObject(i)))
                }
            }

            val imgArray = obj.optJSONArray("imageBlocks")
            if (imgArray != null) {
                for (i in 0 until imgArray.length()) {
                    page.imageBlocks.add(EditableImageBlock.fromJsonObject(imgArray.getJSONObject(i)))
                }
            }

            return page
        }
    }
}

// ==========================================
// 2. OFFICE SUITE MODELS (SPREADSHEETS & DOCUMENTS)
// ==========================================

data class SpreadsheetGrid(
    val columnsCount: Int = 8,
    val rowsCount: Int = 15,
    val cells: MutableMap<String, String> = mutableMapOf() // Key: "A1", "B4", etc., Value: cell formula or value
) {
    fun toJsonObject(): JSONObject = JSONObject().apply {
        put("columnsCount", columnsCount)
        put("rowsCount", rowsCount)
        
        val cellsObj = JSONObject()
        cells.forEach { (key, value) -> cellsObj.put(key, value) }
        put("cells", cellsObj)
    }

    companion object {
        fun fromJsonObject(obj: JSONObject): SpreadsheetGrid {
            val grid = SpreadsheetGrid(
                columnsCount = obj.optInt("columnsCount", 8),
                rowsCount = obj.optInt("rowsCount", 15)
            )
            val cellsObj = obj.optJSONObject("cells")
            if (cellsObj != null) {
                val keys = cellsObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    grid.cells[key] = cellsObj.getString(key)
                }
            }
            return grid
        }
    }
}

data class WordDocument(
    var title: String = "Untitled Document",
    val paragraphs: MutableList<String> = mutableListOf(),
    val tableRows: MutableList<List<String>> = mutableListOf() // A single simple table
) {
    fun toJsonObject(): JSONObject = JSONObject().apply {
        put("title", title)
        
        val paragraphsArray = JSONArray()
        paragraphs.forEach { paragraphsArray.put(it) }
        put("paragraphs", paragraphsArray)

        val tableArray = JSONArray()
        tableRows.forEach { row ->
            val rowArray = JSONArray()
            row.forEach { rowArray.put(it) }
            tableArray.put(rowArray)
        }
        put("tableRows", tableArray)
    }

    companion object {
        fun fromJsonObject(obj: JSONObject): WordDocument {
            val doc = WordDocument(
                title = obj.optString("title", "Untitled Document")
            )
            
            val pArray = obj.optJSONArray("paragraphs")
            if (pArray != null) {
                for (i in 0 until pArray.length()) {
                    doc.paragraphs.add(pArray.getString(i))
                }
            }

            val tArray = obj.optJSONArray("tableRows")
            if (tArray != null) {
                for (i in 0 until tArray.length()) {
                    val rowArray = tArray.getJSONArray(i)
                    val row = mutableListOf<String>()
                    for (j in 0 until rowArray.length()) {
                        row.add(rowArray.getString(j))
                    }
                    doc.tableRows.add(row)
                }
            }
            return doc
        }
    }
}

// ==========================================
// 3. POWERPOINT SLIDES MODELS
// ==========================================

data class SlideItem(
    val id: String,
    var title: String = "Double-click to Edit",
    var bodyText: String = "Lorem ipsum dolor sit amet, consectetur adipiscing elit.",
    var layoutType: String = "TITLE_AND_BODY", // "TITLE_ONLY", "TITLE_AND_BODY", "SPLIT", "CARD"
    var backgroundGradientStart: String = "#1A1A24",
    var backgroundGradientEnd: String = "#121216",
    var shapeType: String = "NONE", // "CIRCLE", "RECTANGLE", "TRIANGLE", "NONE"
    var shapeColor: String = "#3F51B5",
    var activeTransition: String = "FADE" // "FADE", "SLIDE", "ZOOM"
) {
    fun toJsonObject(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("bodyText", bodyText)
        put("layoutType", layoutType)
        put("backgroundGradientStart", backgroundGradientStart)
        put("backgroundGradientEnd", backgroundGradientEnd)
        put("shapeType", shapeType)
        put("shapeColor", shapeColor)
        put("activeTransition", activeTransition)
    }

    companion object {
        fun fromJsonObject(obj: JSONObject): SlideItem {
            return SlideItem(
                id = obj.getString("id"),
                title = obj.optString("title", "Double-click to Edit"),
                bodyText = obj.optString("bodyText", ""),
                layoutType = obj.optString("layoutType", "TITLE_AND_BODY"),
                backgroundGradientStart = obj.optString("backgroundGradientStart", "#1A1A24"),
                backgroundGradientEnd = obj.optString("backgroundGradientEnd", "#121216"),
                shapeType = obj.optString("shapeType", "NONE"),
                shapeColor = obj.optString("shapeColor", "#3F51B5"),
                activeTransition = obj.optString("activeTransition", "FADE")
            )
        }
    }
}

data class PresentationDeck(
    val slides: MutableList<SlideItem> = mutableListOf()
) {
    fun toJsonObject(): JSONObject = JSONObject().apply {
        val slidesArray = JSONArray()
        slides.forEach { slidesArray.put(it.toJsonObject()) }
        put("slides", slidesArray)
    }

    companion object {
        fun fromJsonObject(obj: JSONObject): PresentationDeck {
            val deck = PresentationDeck()
            val slidesArray = obj.optJSONArray("slides")
            if (slidesArray != null) {
                for (i in 0 until slidesArray.length()) {
                    deck.slides.add(SlideItem.fromJsonObject(slidesArray.getJSONObject(i)))
                }
            }
            return deck
        }
    }
}
