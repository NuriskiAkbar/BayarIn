package id.rhiquest.bayarin

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.textfield.TextInputEditText
import id.rhiquest.bayarin.databinding.ActivityMainBinding
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import androidx.core.graphics.createBitmap
import java.util.Calendar
import java.util.Date

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        starterLayout()
        initEvent()
        bindDataAndObserveDataTransaksi()
        bindDataAndObserveDataItem()
    }

    private fun bindDataAndObserveDataTransaksi() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.dataTransaksi.collect { dataTransaksiModel ->
                    bindDataTransaksiPreview(dataTransaksiModel)
                }
            }
        }
    }

    private fun bindDataTransaksiPreview(dataTransaksiModel: DataTransaksiModel) {
        binding.tvPreviewNamawarung.text = dataTransaksiModel.namaWarung
        binding.tvPreviewNamapelanggan.text = dataTransaksiModel.namaPelanggan
        binding.tvPreviewTanggaltransaksi.text = dataTransaksiModel.tglTransaksi
    }

    private fun bindDataAndObserveDataItem() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.items.collect { list ->
                    val container = binding.containerDynamicItems

                    // Jika jumlah item berubah, rebuild layout
                    if (container.childCount != list.size) {
                        container.removeAllViews()
                        list.forEachIndexed { index, item ->
                            val view = layoutInflater.inflate(
                                R.layout.item_data_transaksi,
                                container,
                                false
                            )

                            val tfNamaItem =
                                view.findViewById<TextInputEditText>(R.id.tf_namaitem_input)
                            val tfJumlah =
                                view.findViewById<TextInputEditText>(R.id.tf_jumlah_input)
                            val tfHarga =
                                view.findViewById<TextInputEditText>(R.id.tf_harga_input)
                            val btnDeleteItem =
                                view.findViewById<FrameLayout>(R.id.btn_deleteitem)

                            // isi nilai awal
                            tfNamaItem.setText(item.namaItem)
                            tfJumlah.setText(item.jumlah)
                            tfHarga.setText(item.harga)

                            // listener perubahan (update ke ViewModel)
                            tfNamaItem.addTextChangedListener {
                                val namaItemBaru = it?.toString().orEmpty()
                                val jumlahBaru = tfJumlah?.text.toString().orEmpty()
                                val hargaBaru = tfHarga?.text.toString().orEmpty()
                                viewModel.updateItem(index, ItemModel(namaItemBaru, jumlahBaru, hargaBaru))
                            }

                            tfJumlah.addTextChangedListener {
                                val namaItemBaru = tfNamaItem?.text.toString().orEmpty()
                                val jumlahBaru = it?.toString().orEmpty()
                                val hargaBaru = tfHarga?.text.toString().orEmpty()
                                viewModel.updateItem(index, ItemModel(namaItemBaru, jumlahBaru, hargaBaru))
                            }

                            tfHarga.addTextChangedListener {
                                val namaItemBaru = tfNamaItem?.text.toString().orEmpty()
                                val jumlahBaru = tfJumlah?.text.toString().orEmpty()
                                val hargaBaru = it?.toString().orEmpty()
                                viewModel.updateItem(index, ItemModel(namaItemBaru, jumlahBaru, hargaBaru))
                            }

                            btnDeleteItem.setOnClickListener {
                                viewModel.removeItem(index)
                            }

                            container.addView(view)
                        }
                    } else {
                        // Kalau jumlah item sama, update isi field saja (tanpa rebuild)
                        list.forEachIndexed { index, item ->
                            val view = container.getChildAt(index)
                            val tfNamaItem =
                                view.findViewById<TextInputEditText>(R.id.tf_namaitem_input)
                            val tfJumlah =
                                view.findViewById<TextInputEditText>(R.id.tf_jumlah_input)
                            val tfHarga =
                                view.findViewById<TextInputEditText>(R.id.tf_harga_input)

                            if (tfNamaItem.text.toString() != item.namaItem)
                                tfNamaItem.setText(item.namaItem)

                            if (tfJumlah.text.toString() != item.jumlah)
                                tfJumlah.setText(item.jumlah)

                            if (tfHarga.text.toString() != item.harga)
                                tfHarga.setText(item.harga)
                        }
                    }
                    bindItemsPreview(list)

                    val total = viewModel.getTotalAllItem()
                    binding.tvTotal.text = total.toString()
                }
            }
        }
    }

    private fun bindItemsPreview(list: List<ItemModel>) {
        val container = binding.llContaineritempreview
        container.removeAllViews()

        val items = viewModel.items.value
        var total = 0
        val inflater = LayoutInflater.from(this)

        items.forEachIndexed { index, model ->
            val itemView = inflater.inflate(R.layout.item_data_preview, container, false)
            val tvNamaItem = itemView.findViewById<TextView>(R.id.item_namaitem)
            val tvHargaItem = itemView.findViewById<TextView>(R.id.item_calculation)

            tvNamaItem.text = "${index + 1}. ${model.namaItem}"
            tvHargaItem.text = "${model.jumlah} x ${model.harga} = Rp.${calculation(model.jumlah, model.harga)}"
            container.addView(itemView)
        }
    }

    private fun initEvent() {
        binding.btnTambahitem.setOnClickListener {
            viewModel.addItem()
        }

        binding.tfNamawarung.addTextChangedListener {
            val inputedText = it.toString()
            viewModel.updateNamaWarung(inputedText)
        }

        binding.tfNamapelanggan.addTextChangedListener{
            val inputedText = it.toString()
            viewModel.updateNamaPelanggan(inputedText)
        }

        binding.tfTgltransaksi.addTextChangedListener {
            val inputedText = it.toString()
            viewModel.updateTanggalTransaksi(inputedText)
        }

        binding.btnGenerateTopdf.setOnClickListener {
            val getView = binding.llPreviewContainer
            exportToPdf(getView, "Nota_ku")
        }
        binding.btnGenerateToimage.setOnClickListener {
            val getView = binding.llPreviewContainer
            exportToImage(getView, "Notaku")
        }
    }

    private fun starterLayout() {
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val tahunSekarang = Calendar.getInstance().get(Calendar.YEAR)
        val versiApp = "1.0.0 Beta 1"
        binding.tvCopyright.text = "© $tahunSekarang Riki • Dev • Versi Apk $versiApp"
    }

    private fun exportToImage(view: View, fileName: String) {
        // Render view jadi bitmap
        val bitmap = createBitmap(view.width, view.height)
        val canvas = Canvas(bitmap)
        view.draw(canvas)

        val directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
        val file = File(directory, "$fileName.png")

        FileOutputStream(file).use { output ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
        }

        Toast.makeText(view.context, "Gambar tersimpan di: ${file.absolutePath}", Toast.LENGTH_LONG).show()

    }

    private fun exportToPdf(view: View, fileName: String) {
        view.measure(
            View.MeasureSpec.makeMeasureSpec(view.width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        view.layout(0, 0, view.measuredWidth, view.measuredHeight)

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(view.width, view.height, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        view.draw(canvas)
        document.finishPage(page)

        val directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
        val file = File(directory, "$fileName.pdf")

        FileOutputStream(file).use { output ->
            document.writeTo(output)
        }

        document.close()
        Toast.makeText(view.context, "PDF tersimpan di: ${file.absolutePath}", Toast.LENGTH_LONG).show()
    }

    private fun calculation(jumlah: String, harga: String): Int {
        val jumlahInt = jumlah.toIntOrNull() ?: 0
        val hargaInt = harga.toIntOrNull() ?: 0
        return jumlahInt * hargaInt
    }
}
