package com.example.myinventory

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "Inventory.db"
        const val DATABASE_VERSION = 1
        const val TABLE_PRODUCTS = "products"
        const val COL_ID = "id"
        const val COL_NAME = "name"
        const val COL_PRICE = "price"
        const val COL_QUANTITY = "quantity"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE $TABLE_PRODUCTS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME TEXT NOT NULL,
                $COL_PRICE REAL NOT NULL,
                $COL_QUANTITY INTEGER NOT NULL
            )"""
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCTS")
        onCreate(db)
    }

    // CREATE
    fun insertProduct(name: String, price: Double, quantity: Int): Long {
        val values = ContentValues().apply {
            put(COL_NAME, name)
            put(COL_PRICE, price)
            put(COL_QUANTITY, quantity)
        }
        return writableDatabase.insert(TABLE_PRODUCTS, null, values)
    }

    // READ
    fun getAllProducts(): List<Product> {
        val list = mutableListOf<Product>()
        val cursor = readableDatabase.query(
            TABLE_PRODUCTS, null, null, null, null, null, "$COL_ID DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    Product(
                        id = it.getInt(it.getColumnIndexOrThrow(COL_ID)),
                        name = it.getString(it.getColumnIndexOrThrow(COL_NAME)),
                        price = it.getDouble(it.getColumnIndexOrThrow(COL_PRICE)),
                        quantity = it.getInt(it.getColumnIndexOrThrow(COL_QUANTITY))
                    )
                )
            }
        }
        return list
    }

    // UPDATE
    fun updateProduct(product: Product): Int {
        val values = ContentValues().apply {
            put(COL_NAME, product.name)
            put(COL_PRICE, product.price)
            put(COL_QUANTITY, product.quantity)
        }
        return writableDatabase.update(
            TABLE_PRODUCTS, values, "$COL_ID = ?", arrayOf(product.id.toString())
        )
    }

    // DELETE
    fun deleteProduct(id: Int): Int {
        return writableDatabase.delete(
            TABLE_PRODUCTS, "$COL_ID = ?", arrayOf(id.toString())
        )
    }
}
