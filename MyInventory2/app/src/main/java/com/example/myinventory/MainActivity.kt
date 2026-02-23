package com.example.myinventory

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var adapter: ProductAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmpty: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        db = DatabaseHelper(this)
        recyclerView = findViewById(R.id.recyclerView)
        tvEmpty = findViewById(R.id.tvEmpty)

        adapter = ProductAdapter(
            mutableListOf(),
            onEdit = { showDialog(it) },
            onDelete = { confirmDelete(it) }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            showDialog(null)
        }

        loadData()
    }

    private fun loadData() {
        val list = db.getAllProducts()
        adapter.updateData(list)
        tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        recyclerView.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun showDialog(product: Product?) {
        val view = layoutInflater.inflate(R.layout.dialog_product, null)
        val etName = view.findViewById<EditText>(R.id.etName)
        val etPrice = view.findViewById<EditText>(R.id.etPrice)
        val etQty = view.findViewById<EditText>(R.id.etQty)

        product?.let {
            etName.setText(it.name)
            etPrice.setText(it.price.toString())
            etQty.setText(it.quantity.toString())
        }

        AlertDialog.Builder(this)
            .setTitle(if (product == null) "➕ เพิ่มสินค้า" else "✏️ แก้ไขสินค้า")
            .setView(view)
            .setPositiveButton(if (product == null) "เพิ่ม" else "บันทึก") { _, _ ->
                val name = etName.text.toString().trim()
                val price = etPrice.text.toString().toDoubleOrNull()
                val qty = etQty.text.toString().toIntOrNull()

                if (name.isEmpty() || price == null || qty == null) {
                    Toast.makeText(this, "กรุณากรอกข้อมูลให้ครบถ้วน", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (product == null) {
                    db.insertProduct(name, price, qty)
                    Toast.makeText(this, "เพิ่มสินค้าสำเร็จ ✅", Toast.LENGTH_SHORT).show()
                } else {
                    db.updateProduct(product.copy(name = name, price = price, quantity = qty))
                    Toast.makeText(this, "แก้ไขสำเร็จ ✅", Toast.LENGTH_SHORT).show()
                }
                loadData()
            }
            .setNegativeButton("ยกเลิก", null)
            .show()
    }

    private fun confirmDelete(product: Product) {
        AlertDialog.Builder(this)
            .setTitle("🗑️ ลบสินค้า")
            .setMessage("ต้องการลบ \"${product.name}\" ออกจากระบบ?")
            .setPositiveButton("ลบ") { _, _ ->
                db.deleteProduct(product.id)
                Toast.makeText(this, "ลบสินค้าแล้ว", Toast.LENGTH_SHORT).show()
                loadData()
            }
            .setNegativeButton("ยกเลิก", null)
            .show()
    }
}
