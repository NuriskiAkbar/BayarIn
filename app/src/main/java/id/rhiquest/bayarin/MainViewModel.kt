package id.rhiquest.bayarin

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainViewModel: ViewModel() {
    private val _items = MutableStateFlow<List<ItemModel>>(emptyList())
    val items: StateFlow<List<ItemModel>> = _items.asStateFlow()

    fun addItem(){
        _items.value = _items.value + ItemModel()
    }

    fun removeItem(index: Int){
        _items.value = _items.value.toMutableList().apply {
            if (index in indices) removeAt(index)
        }
    }

    fun updateItem(index: Int, newItem: ItemModel){
        _items.value = _items.value.toMutableList().apply {
            if (index in indices) this[index] = newItem
        }
    }

    fun getTotalAllItem(): Int? {
        var total = 0
        _items.value.forEachIndexed { index, model ->
            val jumlah = model.jumlah.toIntOrNull() ?: 0
            val harga = model.harga.toIntOrNull() ?: 0
            total += jumlah * harga
        }
        return total
    }

    private val _dataTransaksi = MutableStateFlow(DataTransaksiModel())
    val dataTransaksi = _dataTransaksi.asStateFlow()

    fun updateNamaWarung(value: String){
        _dataTransaksi.value = _dataTransaksi.value.copy(namaWarung = value)
    }

    fun updateNamaPelanggan(value: String){
        _dataTransaksi.value = _dataTransaksi.value.copy(namaPelanggan = value)
    }

    fun updateTanggalTransaksi(value: String){
        _dataTransaksi.value = _dataTransaksi.value.copy(tglTransaksi = value)
    }
}