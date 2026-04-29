package com.randwise.app.ui.budget

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.randwise.app.data.model.BudgetGoal
import com.randwise.app.data.repository.AppRepository
import com.randwise.app.databinding.FragmentBudgetBinding
import com.randwise.app.util.CurrencyUtils
import com.randwise.app.util.DateUtils
import com.randwise.app.util.SessionManager
import kotlinx.coroutines.launch
import java.util.*

/**
 * Budget Goals fragment.
 * Lets the user set a minimum and maximum monthly spending goal using SeekBars.
 * Max goal range: R 0 – R 50 000. Each SeekBar step = R 100.
 * Author: RandWise
 */
class BudgetFragment : Fragment() {

    private val TAG = "BudgetFragment"
    private var _binding: FragmentBudgetBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: AppRepository
    private var userId = -1L
    private var existingGoal: BudgetGoal? = null

    // SeekBar constants
    private val STEP_CENTS = 10_000L   // R 100 per step
    private val MAX_STEPS  = 500        // max = 500 × R100 = R 50 000

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBudgetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = AppRepository(requireContext())
        userId     = SessionManager.getUserId(requireContext())

        val cal = Calendar.getInstance()
        binding.tvMonthYear.text =
            "${cal.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.getDefault())} ${cal.get(Calendar.YEAR)}"

        setupSeekBars()
        loadCurrentGoal()
        setupSaveButton()
    }

    private fun setupSeekBars() {
        binding.seekBarMin.max = MAX_STEPS
        binding.seekBarMax.max = MAX_STEPS

        binding.seekBarMin.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, progress: Int, fromUser: Boolean) {
                val cents = progress * STEP_CENTS
                binding.tvMinValue.text = CurrencyUtils.formatCents(cents)
                // Enforce min ≤ max
                if (binding.seekBarMax.progress < progress) {
                    binding.seekBarMax.progress = progress
                }
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        })

        binding.seekBarMax.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, progress: Int, fromUser: Boolean) {
                val cents = progress * STEP_CENTS
                binding.tvMaxValue.text = CurrencyUtils.formatCents(cents)
                // Enforce max ≥ min
                if (binding.seekBarMin.progress > progress) {
                    binding.seekBarMin.progress = progress
                }
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        })
    }

    private fun loadCurrentGoal() {
        lifecycleScope.launch {
            val month = DateUtils.currentMonth()
            val year  = DateUtils.currentYear()
            val goal  = repository.getBudgetGoal(userId, month, year)
            existingGoal = goal

            if (goal != null) {
                val minSteps = (goal.minGoalCents / STEP_CENTS).toInt().coerceIn(0, MAX_STEPS)
                val maxSteps = (goal.maxGoalCents / STEP_CENTS).toInt().coerceIn(0, MAX_STEPS)
                binding.seekBarMin.progress = minSteps
                binding.seekBarMax.progress = maxSteps
                binding.tvMinValue.text = CurrencyUtils.formatCents(goal.minGoalCents)
                binding.tvMaxValue.text = CurrencyUtils.formatCents(goal.maxGoalCents)
                Log.d(TAG, "Loaded goal: min=${goal.minGoalCents}c max=${goal.maxGoalCents}c")
            } else {
                // Sensible defaults
                binding.seekBarMin.progress = 20   // R 2 000 min
                binding.seekBarMax.progress = 80   // R 8 000 max
                binding.tvMinValue.text = CurrencyUtils.formatCents(20 * STEP_CENTS)
                binding.tvMaxValue.text = CurrencyUtils.formatCents(80 * STEP_CENTS)
            }
        }
    }

    private fun setupSaveButton() {
        binding.btnSaveBudget.setOnClickListener {
            val minCents = binding.seekBarMin.progress.toLong() * STEP_CENTS
            val maxCents = binding.seekBarMax.progress.toLong() * STEP_CENTS

            if (maxCents == 0L) {
                Toast.makeText(requireContext(), "Please set a budget greater than R 0.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val goal = BudgetGoal(
                    userId       = userId,
                    month        = DateUtils.currentMonth(),
                    year         = DateUtils.currentYear(),
                    minGoalCents = minCents,
                    maxGoalCents = maxCents
                )
                repository.saveBudgetGoal(goal)
                Log.i(TAG, "Saved budget goal min=$minCents max=$maxCents")
                Toast.makeText(
                    requireContext(),
                    "Budget saved: ${CurrencyUtils.formatCents(minCents)} – ${CurrencyUtils.formatCents(maxCents)}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
