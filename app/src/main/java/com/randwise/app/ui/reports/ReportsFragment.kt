package com.randwise.app.ui.reports

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.PercentFormatter
import com.google.android.material.datepicker.MaterialDatePicker
import com.randwise.app.data.repository.AppRepository
import com.randwise.app.databinding.FragmentReportsBinding
import com.randwise.app.util.CurrencyUtils
import com.randwise.app.util.DateUtils
import com.randwise.app.util.SessionManager
import kotlinx.coroutines.launch

/**
 * Reports fragment.
 * Shows total spending per category for a user-selectable period as a pie chart and a table.
 * Author: RandWise
 * Reference: MPAndroidChart — https://github.com/PhilJay/MPAndroidChart
 */
class ReportsFragment : Fragment() {

    private val TAG = "ReportsFragment"
    private var _binding: FragmentReportsBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: AppRepository
    private var userId    = -1L
    private var fromMillis = DateUtils.startOfMonth()
    private var toMillis   = DateUtils.endOfMonth()

    private lateinit var adapter: CategorySpendAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReportsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = AppRepository(requireContext())
        userId     = SessionManager.getUserId(requireContext())

        setupChart()
        setupAdapter()
        setupPeriodButtons()
        loadData()
    }

    private fun setupChart() {
        binding.pieChart.apply {
            setUsePercentValues(true)
            description.isEnabled = false
            isDrawHoleEnabled = true
            holeRadius = 40f
            setHoleColor(Color.TRANSPARENT)
            setEntryLabelColor(Color.BLACK)
            setEntryLabelTextSize(11f)
            legend.isEnabled = true
        }
    }

    private fun setupAdapter() {
        adapter = CategorySpendAdapter()
        binding.rvCategorySpends.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCategorySpends.adapter = adapter
    }

    private fun setupPeriodButtons() {
        updatePeriodLabel()

        binding.chipThisMonth.setOnClickListener {
            fromMillis = DateUtils.startOfMonth()
            toMillis   = DateUtils.endOfMonth()
            updatePeriodLabel()
            loadData()
        }

        binding.chipLastMonth.setOnClickListener {
            val cal = java.util.Calendar.getInstance()
            cal.add(java.util.Calendar.MONTH, -1)
            val month = cal.get(java.util.Calendar.MONTH) + 1
            val year  = cal.get(java.util.Calendar.YEAR)
            fromMillis = DateUtils.startOfMonth(year, month)
            toMillis   = DateUtils.endOfMonth(year, month)
            updatePeriodLabel()
            loadData()
        }

        binding.btnPickPeriod.setOnClickListener {
            val picker = MaterialDatePicker.Builder.dateRangePicker()
                .setTitleText("Select period")
                .build()
            picker.addOnPositiveButtonClickListener { selection ->
                fromMillis = selection.first ?: return@addOnPositiveButtonClickListener
                toMillis   = selection.second ?: return@addOnPositiveButtonClickListener
                updatePeriodLabel()
                loadData()
            }
            picker.show(parentFragmentManager, "report_period_picker")
        }
    }

    private fun updatePeriodLabel() {
        binding.tvPeriodLabel.text =
            "${DateUtils.formatDate(fromMillis)} – ${DateUtils.formatDate(toMillis)}"
    }

    private fun loadData() {
        lifecycleScope.launch {
            val spends = repository.getCategorySpends(userId, fromMillis, toMillis)
            val total  = repository.getTotalSpent(userId, fromMillis, toMillis)

            Log.d(TAG, "Loaded ${spends.size} category spends, total=${CurrencyUtils.formatCents(total)}")

            binding.tvTotalSpent.text = "Total: ${CurrencyUtils.formatCents(total)}"
            binding.tvEmpty.visibility = if (spends.isEmpty()) View.VISIBLE else View.GONE
            binding.pieChart.visibility = if (spends.isEmpty()) View.GONE else View.VISIBLE

            // Build pie chart
            val entries = spends.map { PieEntry(it.totalCents.toFloat(), it.categoryName) }
            val colours = spends.map {
                try { Color.parseColor(it.categoryColour) } catch (e: Exception) { Color.GRAY }
            }
            val dataSet = PieDataSet(entries, "").apply {
                colors = colours
                valueFormatter = PercentFormatter(binding.pieChart)
                valueTextSize = 11f
                valueTextColor = Color.WHITE
            }
            binding.pieChart.data = PieData(dataSet)
            binding.pieChart.invalidate()

            // Update RecyclerView table
            adapter.submitList(spends)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
