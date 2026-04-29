package com.randwise.app.ui.expenses

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.datepicker.MaterialDatePicker
import com.randwise.app.R
import com.randwise.app.databinding.FragmentExpensesBinding
import com.randwise.app.util.DateUtils
import com.randwise.app.util.SessionManager

/**
 * Displays a list of expense entries for a user-selectable period.
 * Uses a date range picker from the Material Components library.
 * Author: RandWise
 */
class ExpensesFragment : Fragment() {

    private val TAG = "ExpensesFragment"
    private var _binding: FragmentExpensesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ExpensesViewModel by viewModels()
    private lateinit var adapter: ExpenseAdapter
    private var userId = -1L

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExpensesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        userId = SessionManager.getUserId(requireContext())
        viewModel.init(userId)

        setupRecyclerView()
        observeExpenses()
        setupListeners()
    }

    private fun setupRecyclerView() {
        adapter = ExpenseAdapter(
            onItemClick = { expense ->
                // Navigate to edit screen, passing the expense ID
                val action = ExpensesFragmentDirections
                    .actionExpensesToAddExpense(expenseId = expense.id)
                findNavController().navigate(action)
            },
            onPhotoClick = { photoPath ->
                // Navigate to full-screen photo viewer
                val action = ExpensesFragmentDirections
                    .actionExpensesToPhotoView(photoPath = photoPath)
                findNavController().navigate(action)
            }
        )
        binding.rvExpenses.layoutManager = LinearLayoutManager(requireContext())
        binding.rvExpenses.adapter = adapter
    }

    private fun observeExpenses() {
        viewModel.observeExpenses(userId).observe(viewLifecycleOwner) { expenses ->
            Log.d(TAG, "Loaded ${expenses.size} expenses")
            adapter.submitList(expenses)
            binding.tvEmpty.visibility = if (expenses.isEmpty()) View.VISIBLE else View.GONE
        }
        updatePeriodLabel()
    }

    private fun setupListeners() {
        binding.fabAddExpense.setOnClickListener {
            val action = ExpensesFragmentDirections
                .actionExpensesToAddExpense(expenseId = -1L)
            findNavController().navigate(action)
        }

        binding.btnPickPeriod.setOnClickListener {
            showDateRangePicker()
        }

        binding.chipThisMonth.setOnClickListener {
            val from = DateUtils.startOfMonth()
            val to   = DateUtils.endOfMonth()
            viewModel.updatePeriod(from, to)
            observeExpenses()
        }

        binding.chipLastMonth.setOnClickListener {
            val cal = java.util.Calendar.getInstance()
            cal.add(java.util.Calendar.MONTH, -1)
            val month = cal.get(java.util.Calendar.MONTH) + 1
            val year  = cal.get(java.util.Calendar.YEAR)
            viewModel.updatePeriod(DateUtils.startOfMonth(year, month), DateUtils.endOfMonth(year, month))
            observeExpenses()
        }
    }

    private fun showDateRangePicker() {
        val picker = MaterialDatePicker.Builder.dateRangePicker()
            .setTitleText("Select period")
            .build()

        picker.addOnPositiveButtonClickListener { selection ->
            val from = selection.first ?: return@addOnPositiveButtonClickListener
            val to   = selection.second ?: return@addOnPositiveButtonClickListener
            viewModel.updatePeriod(from, to)
            observeExpenses()
            Log.d(TAG, "Period selected: ${DateUtils.formatDate(from)} – ${DateUtils.formatDate(to)}")
        }
        picker.show(parentFragmentManager, "date_range_picker")
    }

    private fun updatePeriodLabel() {
        val from = viewModel.periodFrom.value ?: DateUtils.startOfMonth()
        val to   = viewModel.periodTo.value   ?: DateUtils.endOfMonth()
        binding.tvPeriodLabel.text =
            "${DateUtils.formatDate(from)} – ${DateUtils.formatDate(to)}"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
