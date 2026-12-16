package com.mohamedelhajri.store

import android.content.Context
import org.json.JSONObject

/** One product row in the local catalog (assets/catalog.json). */
data class Product(
    val id: String,
    val name: String,
    val category: String,
    val price: Int,
    val oldPrice: Int,
    val currency: String,
    val rating: Double,
    val sold: Int,
    val image: String,
    val bullets: List<String>,
    val description: String
)

data class Category(val id: String, val name: String, val icon: String)

data class StoreInfo(val name: String, val currency: String, val whatsapp: String, val cod: Boolean)

data class Catalog(
    val store: StoreInfo,
    val categories: List<Category>,
    val products: List<Product>
) {
    fun byCategory(id: String): List<Product> =
        if (id == "all") products else products.filter { it.category == id }

    fun search(query: String): List<Product> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()
        return products.filter {
            it.name.contains(q, ignoreCase = true) || it.description.contains(q, ignoreCase = true)
        }
    }
}

/**
 * Loads the catalog once from assets with org.json (no extra dependency).
 * The catalog is a plain JSON file, so products can be replaced without
 * touching the code: edit assets/catalog.json and rebuild.
 */
object CatalogRepository {
    @Volatile
    private var cached: Catalog? = null

    fun load(context: Context): Catalog {
        cached?.let { return it }
        val text = context.assets.open("catalog.json").bufferedReader().use { it.readText() }
        val root = JSONObject(text)

        val s = root.getJSONObject("store")
        val store = StoreInfo(
            name = s.optString("name", "متجر"),
            currency = s.optString("currency", "MAD"),
            whatsapp = s.optString("whatsapp", ""),
            cod = s.optBoolean("cod", true)
        )

        val cats = mutableListOf<Category>()
        val catsArray = root.getJSONArray("categories")
        for (i in 0 until catsArray.length()) {
            val c = catsArray.getJSONObject(i)
            cats.add(
                Category(
                    id = c.getString("id"),
                    name = c.getString("name"),
                    icon = c.optString("icon", "")
                )
            )
        }

        val prods = mutableListOf<Product>()
        val prodsArray = root.getJSONArray("products")
        for (i in 0 until prodsArray.length()) {
            val p = prodsArray.getJSONObject(i)
            val bullets = mutableListOf<String>()
            p.optJSONArray("bullets")?.let { b ->
                for (j in 0 until b.length()) bullets.add(b.getString(j))
            }
            prods.add(
                Product(
                    id = p.getString("id"),
                    name = p.getString("name"),
                    category = p.getString("category"),
                    price = p.optInt("price", 0),
                    oldPrice = p.optInt("oldPrice", 0),
                    currency = p.optString("currency", store.currency),
                    rating = p.optDouble("rating", 4.5),
                    sold = p.optInt("sold", 0),
                    image = p.optString("image", ""),
                    bullets = bullets,
                    description = p.optString("description", "")
                )
            )
        }

        val catalog = Catalog(store, cats, prods)
        cached = catalog
        return catalog
    }
}
