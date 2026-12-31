package com.oiyx.filemanager.ui

import android.app.AlertDialog
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.oiyx.filemanager.R
import com.oiyx.filemanager.adapter.FileAdapter
import com.oiyx.filemanager.databinding.FragmentFilesBinding
import com.oiyx.filemanager.model.FileItem
import java.io.File

class FilesFragment : Fragment() {

    private var _binding: FragmentFilesBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: FileAdapter
    private var currentPath: File = Environment.getExternalStorageDirectory()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFilesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = FileAdapter(
            onItemClick = { item ->
                if (item.isDirectory || item.name == "..") {
                    navigateTo(item.file)
                } else {
                    Toast.makeText(requireContext(), "Open: ${item.name}", Toast.LENGTH_SHORT).show()
                }
            },
            onItemLongClick = { item ->
                showOptionsDialog(item)
            }
        )

        binding.recyclerFiles.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerFiles.adapter = adapter

        binding.swipeRefresh.setColorSchemeResources(R.color.oiyx_yellow)
        binding.swipeRefresh.setOnRefreshListener { loadFiles() }

        binding.fabNewFolder.setOnClickListener { showNewFolderDialog() }

        loadFiles()
    }

    private fun navigateTo(file: File) {
        if (file.exists() && file.isDirectory) {
            currentPath = file
            loadFiles()
        }
    }

    private fun loadFiles() {
        binding.swipeRefresh.isRefreshing = true
        binding.tvPath.text = currentPath.absolutePath

        val items = mutableListOf<FileItem>()

        // Parent directory
        currentPath.parentFile?.let { parent ->
            items.add(FileItem(parent, name = ".."))
        }

        val files = currentPath.listFiles()
        if (files != null) {
            val sorted = files.sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() }))
            sorted.forEach { items.add(FileItem(it)) }
        }

        adapter.submitList(items)
        binding.tvEmpty.visibility = if (items.size <= 1) View.VISIBLE else View.GONE
        binding.swipeRefresh.isRefreshing = false
    }

    private fun showNewFolderDialog() {
        val input = EditText(requireContext()).apply {
            hint = "Folder name"
            setTextColor(resources.getColor(R.color.oiyx_text_primary, null))
            setHintTextColor(resources.getColor(R.color.oiyx_text_secondary, null))
        }

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.new_folder)
            .setView(input)
            .setPositiveButton("Create") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isNotEmpty()) {
                    val newDir = File(currentPath, name)
                    if (newDir.mkdir()) {
                        Toast.makeText(requireContext(), "Created: $name", Toast.LENGTH_SHORT).show()
                        loadFiles()
                    } else {
                        Toast.makeText(requireContext(), "Failed to create folder", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showOptionsDialog(item: FileItem) {
        if (item.name == "..") return

        val options = arrayOf(
            getString(R.string.rename),
            getString(R.string.delete),
            getString(R.string.properties)
        )

        AlertDialog.Builder(requireContext())
            .setTitle(item.name)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showRenameDialog(item)
                    1 -> confirmDelete(item)
                    2 -> showProperties(item)
                }
            }
            .show()
    }

    private fun showRenameDialog(item: FileItem) {
        val input = EditText(requireContext()).apply {
            setText(item.name)
            setTextColor(resources.getColor(R.color.oiyx_text_primary, null))
        }

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.rename)
            .setView(input)
            .setPositiveButton("Rename") { _, _ ->
                val newName = input.text.toString().trim()
                if (newName.isNotEmpty() && newName != item.name) {
                    val newFile = File(item.file.parent, newName)
                    if (item.file.renameTo(newFile)) {
                        Toast.makeText(requireContext(), "Renamed", Toast.LENGTH_SHORT).show()
                        loadFiles()
                    } else {
                        Toast.makeText(requireContext(), "Rename failed", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun confirmDelete(item: FileItem) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.delete)
            .setMessage("Delete \"${item.name}\"?")
            .setPositiveButton("Delete") { _, _ ->
                val success = if (item.isDirectory) item.file.deleteRecursively() else item.file.delete()
                if (success) {
                    Toast.makeText(requireContext(), "Deleted", Toast.LENGTH_SHORT).show()
                    loadFiles()
                } else {
                    Toast.makeText(requireContext(), "Delete failed", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showProperties(item: FileItem) {
        val msg = """
            Name: ${item.name}
            Path: ${item.file.absolutePath}
            Type: ${if (item.isDirectory) "Folder" else "File"}
            Size: ${item.displaySize}
            Modified: ${item.displayDate}
            Readable: ${item.file.canRead()}
            Writable: ${item.file.canWrite()}
        """.trimIndent()

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.properties)
            .setMessage(msg)
            .setPositiveButton("OK", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
