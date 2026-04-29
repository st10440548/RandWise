package com.randwise.app.ui.expenses

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.randwise.app.data.model.Category
import com.randwise.app.data.model.Expense
import com.randwise.app.databinding.FragmentAddExpenseBinding
import com.randwise.app.util.CurrencyUtils
import com.randwise.app.util.DateUtils
import com.randwise.app.util.SessionManager
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

/**
 * Fragment for adding a new expense or editing an existing one.
 * Handles camera/gallery photo selection, date/time pickers, and category spinner.
 * Author: RandWise
 * Reference: Camera photo guide — https://developer.android.com/training/camera/photobasics
 */
class AddExpenseFragment : Fragment() {

    private val TAG = "AddExpenseFragment"
    private var _binding: FragmentAddExpenseBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ExpensesViewModel by viewModels()
    private val args: AddExpenseFragmentArgs by navArgs()

    private var userId     = -1L
    private var selectedDateMillis = System.currentTimeMillis()
    private var startTime  = "08:00"
    private var endTime    = "09:00"
    private var photoPath: String? = null
    private var currentPhotoUri: Uri? = null
    private var categories: List<Category> = emptyList()
    private var editingExpense: Expense? = null

    // ── Camera / gallery launchers ─────────────────────────────────────────
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && currentPhotoUri != null) {
            photoPath = currentPhotoUri!!.path?.let {
                // Extract actual file path from content URI workaround
                currentPhotoUri.toString()
            }
            // Use the absolute path stored in photoPath variable
            showPhotoPreview(photoPath)
            Log.d(TAG, "Photo captured: $photoPath")
        }
    }

    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            photoPath = it.toString()
            showPhotoPreview(photoPath)
            Log.d(TAG, "Photo selected from gallery: $photoPath")
        }
    }

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCamera()
        else Toast.makeText(requireContext(), "Camera permission is required to take photos.", Toast.LENGTH_SHORT).show()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddExpenseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        userId = SessionManager.getUserId(requireContext())
        viewModel.init(userId)

        setupDateTimeDisplay()
        observeCategories()
        setupListeners()
        observeSaveResult()

        // Load existing expense if editing
        if (args.expenseId > 0) {
            loadExpense(args.expenseId)
        }
    }

    private fun setupDateTimeDisplay() {
        binding.tvDate.text      = DateUtils.formatDate(selectedDateMillis)
        binding.tvStartTime.text = startTime
        binding.tvEndTime.text   = endTime
    }

    private fun observeCategories() {
        viewModel.categories.observe(viewLifecycleOwner) { cats ->
            categories = cats
            val names = cats.map { it.name }
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, names)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerCategory.adapter = adapter

            // If editing, restore selected category
            editingExpense?.categoryId?.let { catId ->
                val idx = cats.indexOfFirst { it.id == catId }
                if (idx >= 0) binding.spinnerCategory.setSelection(idx)
            }
        }
    }

    private fun setupListeners() {
        binding.tvDate.setOnClickListener { showDatePicker() }
        binding.tvStartTime.setOnClickListener { showTimePicker(isStart = true) }
        binding.tvEndTime.setOnClickListener   { showTimePicker(isStart = false) }

        binding.btnCamera.setOnClickListener {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
                launchCamera()
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }

        binding.btnGallery.setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        binding.btnRemovePhoto.setOnClickListener {
            photoPath = null
            binding.ivPhotoPreview.visibility  = View.GONE
            binding.btnRemovePhoto.visibility  = View.GONE
        }

        binding.btnSave.setOnClickListener { saveExpense() }

        binding.btnDelete.setOnClickListener {
            editingExpense?.let {
                viewModel.deleteExpense(it)
                findNavController().navigateUp()
            }
        }
    }

    private fun showDatePicker() {
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Select expense date")
            .setSelection(selectedDateMillis)
            .build()

        picker.addOnPositiveButtonClickListener { millis ->
            selectedDateMillis = millis
            binding.tvDate.text = DateUtils.formatDate(millis)
        }
        picker.show(parentFragmentManager, "date_picker")
    }

    private fun showTimePicker(isStart: Boolean) {
        val current = if (isStart) startTime else endTime
        val parts   = current.split(":")
        val hour    = parts[0].toIntOrNull() ?: 8
        val minute  = parts[1].toIntOrNull() ?: 0

        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(hour)
            .setMinute(minute)
            .setTitleText(if (isStart) "Start time" else "End time")
            .build()

        picker.addOnPositiveButtonClickListener {
            val time = String.format("%02d:%02d", picker.hour, picker.minute)
            if (isStart) {
                startTime = time
                binding.tvStartTime.text = time
            } else {
                endTime = time
                binding.tvEndTime.text = time
            }
        }
        picker.show(parentFragmentManager, "time_picker_${if (isStart) "start" else "end"}")
    }

    private fun launchCamera() {
        val photoFile = createImageFile()
        currentPhotoUri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.provider",
            photoFile
        )
        photoPath = photoFile.absolutePath
        cameraLauncher.launch(currentPhotoUri)
    }

    private fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("RECEIPT_${timeStamp}_", ".jpg", storageDir)
    }

    private fun showPhotoPreview(path: String?) {
        if (path.isNullOrBlank()) return
        binding.ivPhotoPreview.visibility = View.VISIBLE
        binding.btnRemovePhoto.visibility = View.VISIBLE

        val source: Any = if (path.startsWith("content://")) Uri.parse(path) else File(path)
        Glide.with(this).load(source).centerCrop().into(binding.ivPhotoPreview)
    }

    private fun saveExpense() {
        val description = binding.etDescription.text.toString().trim()
        val amountStr   = binding.etAmount.text.toString().trim()

        // Validation
        var valid = true
        if (description.isEmpty()) {
            binding.etDescription.error = "Please enter a description"; valid = false
        }
        val amountCents = CurrencyUtils.randsToCents(amountStr)
        if (amountCents == null || amountCents <= 0) {
            binding.etAmount.error = "Please enter a valid amount (e.g. 150.00)"; valid = false
        }
        if (!valid) return

        val categoryId = if (categories.isNotEmpty())
            categories[binding.spinnerCategory.selectedItemPosition].id
        else null

        val expense = (editingExpense ?: Expense(
            userId = userId,
            categoryId = categoryId,
            description = description,
            dateMillis = selectedDateMillis,
            startTime = startTime,
            endTime = endTime,
            amountCents = amountCents!!,
            photoPath = photoPath
        )).let {
            if (editingExpense != null) it.copy(
                categoryId  = categoryId,
                description = description,
                dateMillis  = selectedDateMillis,
                startTime   = startTime,
                endTime     = endTime,
                amountCents = amountCents!!,
                photoPath   = photoPath
            ) else it
        }

        viewModel.saveExpense(expense)
    }

    private fun observeSaveResult() {
        viewModel.saveResult.observe(viewLifecycleOwner) { success ->
            if (success) {
                Toast.makeText(requireContext(), "Expense saved!", Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            } else {
                Toast.makeText(requireContext(), "Failed to save. Please try again.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadExpense(expenseId: Long) {
        lifecycleScope.launch {
            val expense = viewModel.run {
                // Use repository directly for one-shot fetch
                AppRepository(requireContext()).getExpenseById(expenseId)
            } ?: return@launch

            editingExpense       = expense
            selectedDateMillis   = expense.dateMillis
            startTime            = expense.startTime
            endTime              = expense.endTime
            photoPath            = expense.photoPath

            binding.etDescription.setText(expense.description)
            binding.etAmount.setText(CurrencyUtils.centsToRands(expense.amountCents).toString())
            binding.tvDate.text      = DateUtils.formatDate(expense.dateMillis)
            binding.tvStartTime.text = expense.startTime
            binding.tvEndTime.text   = expense.endTime
            binding.btnDelete.visibility = View.VISIBLE
            showPhotoPreview(expense.photoPath)
        }
    }

    // Reference the repository in the fragment for one-shot suspend calls
    private val AppRepository = { ctx: android.content.Context -> com.randwise.app.data.repository.AppRepository(ctx) }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
