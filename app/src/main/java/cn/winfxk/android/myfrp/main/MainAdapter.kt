package cn.winfxk.android.myfrp.main

import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import cn.winfxk.android.myfrp.MyApplication
import cn.winfxk.android.myfrp.config.FrpConfig
import java.io.File
import java.io.FileFilter

class MainAdapter(private val main: Main) : ListAdapter<FrpConfig, MainViewHolder>(DiffCallback), FileFilter {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MainViewHolder {
        return MainViewHolder(main)
    }

    override fun onBindViewHolder(holder: MainViewHolder, position: Int) {
        holder.config = getItem(position)
    }

    override fun accept(pathname: File?): Boolean = pathname != null && pathname.isFile

    @Synchronized
    fun reload() {
        submitList(ArrayList<FrpConfig>().apply {
            MyApplication.frpConfigDir.listFiles(this@MainAdapter)?.forEach { file ->
                add(FrpConfig(file))
            }
        })
    }
}
