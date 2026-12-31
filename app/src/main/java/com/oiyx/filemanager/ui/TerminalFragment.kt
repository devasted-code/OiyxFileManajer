package com.oiyx.filemanager.ui

import android.os.Bundle
import android.os.Environment
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.fragment.app.Fragment
import com.oiyx.filemanager.R
import com.oiyx.filemanager.databinding.FragmentTerminalBinding
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

class TerminalFragment : Fragment() {

    private var _binding: FragmentTerminalBinding? = null
    private val binding get() = _binding!!

    private var currentDir: File = Environment.getExternalStorageDirectory()
    private val history = mutableListOf<String>()
    private var historyIndex = -1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTerminalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        appendOutput(getString(R.string.welcome_terminal))
        updatePrompt()

        binding.etCommand.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_SEND ||
                (event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)
            ) {
                executeCommand()
                true
            } else false
        }

        binding.btnClear.setOnClickListener {
            binding.tvTerminal.text = ""
            appendOutput(getString(R.string.welcome_terminal))
            updatePrompt()
        }
    }

    private fun updatePrompt() {
        val shortPath = currentDir.absolutePath
            .replace(Environment.getExternalStorageDirectory().absolutePath, "~")
        binding.tvPrompt.text = "oiyx:$shortPath$ "
    }

    private fun appendOutput(text: String) {
        binding.tvTerminal.append(text)
        binding.scrollTerminal.post {
            binding.scrollTerminal.fullScroll(View.FOCUS_DOWN)
        }
    }

    private fun executeCommand() {
        val cmd = binding.etCommand.text.toString().trim()
        if (cmd.isEmpty()) return

        history.add(cmd)
        historyIndex = history.size

        appendOutput("\n${binding.tvPrompt.text}$cmd\n")
        binding.etCommand.setText("")

        when {
            cmd == "help" -> showHelp()
            cmd == "clear" || cmd == "cls" -> {
                binding.tvTerminal.text = ""
                appendOutput(getString(R.string.welcome_terminal))
            }
            cmd == "pwd" -> appendOutput(currentDir.absolutePath + "\n")
            cmd.startsWith("cd ") -> changeDirectory(cmd.substring(3).trim())
            cmd == "cd" -> {
                currentDir = Environment.getExternalStorageDirectory()
                updatePrompt()
            }
            cmd == "ls" || cmd == "dir" -> listFiles()
            cmd.startsWith("ls ") || cmd.startsWith("dir ") -> listFiles(cmd.substringAfter(" ").trim())
            cmd.startsWith("echo ") -> appendOutput(cmd.substring(5) + "\n")
            cmd == "whoami" -> appendOutput("oiyx\n")
            cmd == "date" -> appendOutput(java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date()) + "\n")
            cmd == "uname" || cmd == "uname -a" -> appendOutput("Oiyx Android Terminal 1.0 (Linux)\n")
            cmd.startsWith("cat ") -> catFile(cmd.substring(4).trim())
            cmd.startsWith("mkdir ") -> mkdir(cmd.substring(6).trim())
            cmd.startsWith("rm ") || cmd.startsWith("rmdir ") -> remove(cmd.substringAfter(" ").trim())
            cmd == "exit" -> appendOutput("Use the back button to exit the app.\n")
            else -> runSystemCommand(cmd)
        }

        updatePrompt()
    }

    private fun showHelp() {
        val help = """
Available commands:
  help          - Show this help
  clear / cls   - Clear terminal
  pwd           - Print working directory
  cd [path]     - Change directory
  ls / dir      - List files
  echo [text]   - Print text
  cat [file]    - Show file content
  mkdir [name]  - Create folder
  rm [name]     - Delete file/folder
  whoami        - Current user
  date          - Current date/time
  uname         - System info

You can also try basic shell commands (limited).
""".trimIndent()
        appendOutput(help + "\n")
    }

    private fun changeDirectory(path: String) {
        val target = when {
            path == "~" || path.isEmpty() -> Environment.getExternalStorageDirectory()
            path == ".." -> currentDir.parentFile ?: currentDir
            path.startsWith("/") -> File(path)
            else -> File(currentDir, path)
        }

        if (target.exists() && target.isDirectory) {
            currentDir = target
        } else {
            appendOutput("cd: no such directory: $path\n")
        }
    }

    private fun listFiles(path: String? = null) {
        val dir = if (path != null) {
            val f = if (path.startsWith("/")) File(path) else File(currentDir, path)
            if (!f.exists() || !f.isDirectory) {
                appendOutput("ls: cannot access '$path': No such file or directory\n")
                return
            }
            f
        } else currentDir

        val files = dir.listFiles()?.sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() }))
        if (files.isNullOrEmpty()) {
            appendOutput("(empty)\n")
            return
        }

        val sb = StringBuilder()
        files.forEach { f ->
            val prefix = if (f.isDirectory) "📁 " else "📄 "
            sb.append("$prefix${f.name}\n")
        }
        appendOutput(sb.toString())
    }

    private fun catFile(name: String) {
        val file = if (name.startsWith("/")) File(name) else File(currentDir, name)
        if (!file.exists() || !file.isFile) {
            appendOutput("cat: $name: No such file\n")
            return
        }
        try {
            val content = file.readText()
            if (content.length > 50000) {
                appendOutput(content.take(50000) + "\n... (truncated)\n")
            } else {
                appendOutput(content + if (!content.endsWith("\n")) "\n" else "")
            }
        } catch (e: Exception) {
            appendOutput("cat: error reading file: ${e.message}\n")
        }
    }

    private fun mkdir(name: String) {
        val dir = File(currentDir, name)
        if (dir.mkdir()) {
            appendOutput("Created directory: $name\n")
        } else {
            appendOutput("mkdir: cannot create directory '$name'\n")
        }
    }

    private fun remove(name: String) {
        val file = File(currentDir, name)
        if (!file.exists()) {
            appendOutput("rm: cannot remove '$name': No such file or directory\n")
            return
        }
        val success = if (file.isDirectory) file.deleteRecursively() else file.delete()
        if (success) {
            appendOutput("Removed: $name\n")
        } else {
            appendOutput("rm: failed to remove '$name'\n")
        }
    }

    private fun runSystemCommand(cmd: String) {
        try {
            val process = ProcessBuilder("sh", "-c", cmd)
                .directory(currentDir)
                .redirectErrorStream(true)
                .start()

            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val output = StringBuilder()
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                output.append(line).append("\n")
            }
            process.waitFor()
            if (output.isNotEmpty()) {
                appendOutput(output.toString())
            } else if (process.exitValue() != 0) {
                appendOutput("Command exited with code ${process.exitValue()}\n")
            }
        } catch (e: Exception) {
            appendOutput("Error: ${e.message}\n")
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
