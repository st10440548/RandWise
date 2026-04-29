package com.randwise.app.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.randwise.app.R
import com.randwise.app.data.repository.AppRepository
import com.randwise.app.databinding.FragmentHomeBinding
import com.randwise.app.ui.auth.LoginActivity
import com.randwise.app.util.CurrencyUtils
import com.randwise.app.util.DateUtils
import com.randwise.app.util.SessionManager
import kotlinx.coroutines.launch
import java.util.*

/**
 * Home/Dashboard fragment.
 * Shows total spending this month vs budget goals and a progress bar.
 * Author: RandWise
 */
class HomeFragment : Fragment() {

    private val TAG = "HomeFragment"
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: AppRepository
    private var userId = -1L

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = AppRepository(requireContext())
        userId = SessionManager.getUserId(requireContext())

        loadUserName()
        observeMonthlyData()
        setupLogout()
    }

    private fun loadUserName() {
        lifecycleScope.launch {
            val user = repository.getUserById(userId)
            binding.tvGreeting.text = "Hi, ${user?.displayName ?: "there"} 👋"
        }
    }

    private fun observeMonthlyData() {
        val month = DateUtils.currentMonth()
        val year  = DateUtils.currentYear()
        val from  = DateUtils.startOfMonth(year, month)
        val to    = DateUtils.endOfMonth(year, month)

        val cal = Calendar.getInstance()
        val monthName = cal.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.getDefault())
        binding.tvMonthLabel.text = "$monthName $year"

        // Observe total spent — updates in real time when expenses are added
        repository.observeTotalSpent(userId, from, to).observe(viewLifecycleOwner) { totalCents ->
            binding.tvTotalSpent.text = CurrencyUtils.formatCents(totalCents)
            Log.d(TAG, "Total spent this month: ${CurrencyUtils.formatCents(totalCents)}")

            lifecycleScope.launch {
                val goal = repository.getBudgetGoal(userId, month, year)
                if (goal != null) {
                    binding.tvMinGoal.text = "Min goal: ${CurrencyUtils.formatCents(goal.minGoalCents)}"
                    binding.tvMaxGoal.text = "Budget: ${CurrencyUtils.formatCents(goal.maxGoalCents)}"
                    binding.layoutBudgetGoals.visibility = View.VISIBLE

                    // Progress bar uses max goal as the ceiling (100%)
                    val maxCents = goal.maxGoalCents.coerceAtLeast(1L)
                    val progress = ((totalCents.toFloat() / maxCents) * 100).toInt().coerceIn(0, 100)
                    binding.progressBudget.progress = progress
                    binding.tvProgressPercent.text = "$progress% of budget used"

                    // Colour feedback: green < 80%, amber 80-99%, red >= 100%
                    val colour = when {
                        progress >= 100 -> requireContext().getColor(R.color.red_700)
                        progress >= 80  -> requireContext().getColor(R.color.amber_700)
                        else            -> requireContext().getColor(R.color.green_700)
                    }
                    binding.progressBudget.setIndicatorColor(colour)

                    // Show overspend warning
                    if (totalCents > goal.maxGoalCents) {
                        val over = totalCents - goal.maxGoalCents
                        binding.tvOverspend.text = "⚠️ Over budget by ${CurrencyUtils.formatCents(over)}"
                        binding.tvOverspend.visibility = View.VISIBLE
                    } else {
                        binding.tvOverspend.visibility = View.GONE
                    }
                } else {
                    binding.layoutBudgetGoals.visibility = View.GONE
                }
            }
        }

        // Daily allowance
        lifecycleScope.launch {
            val goal = repository.getBudgetGoal(userId, month, year)
            if (goal != null) {
                val totalSpent = repository.getTotalSpent(userId, from, to)
                val remaining  = (goal.maxGoalCents - totalSpent).coerceAtLeast(0L)
                val cal2       = Calendar.getInstance()
                val daysLeft   = cal2.getActualMaximum(Calendar.DAY_OF_MONTH) - cal2.get(Calendar.DAY_OF_MONTH) + 1
                val dailyAllowance = if (daysLeft > 0) remaining / daysLeft else 0L
                binding.tvDailyAllowance.text =
                    "Daily allowance: ${CurrencyUtils.formatCents(dailyAllowance)}"
                binding.tvDailyAllowance.visibility = View.VISIBLE
            }
        }
    }

    private fun setupLogout() {
        binding.btnLogout.setOnClickListener {
            SessionManager.clearSession(requireContext())
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            requireActivity().finish()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
