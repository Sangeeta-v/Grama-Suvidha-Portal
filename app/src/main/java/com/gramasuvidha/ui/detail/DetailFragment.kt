package com.gramasuvidha.ui.detail

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.RatingBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.gramasuvidha.GramaSuvidhaApp
import com.gramasuvidha.R
import com.gramasuvidha.adapters.ImageAdapter
import com.gramasuvidha.data.model.ProjectEntity
import com.gramasuvidha.databinding.FragmentDetailBinding
import com.gramasuvidha.viewmodel.ProjectViewModel
import com.gramasuvidha.viewmodel.ProjectViewModelFactory
import kotlinx.coroutines.launch

class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private val args: DetailFragmentArgs by navArgs()

    private val viewModel: ProjectViewModel by viewModels {
        ProjectViewModelFactory((requireActivity().application as GramaSuvidhaApp).repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        observeProjectDetails()
    }

    private fun observeProjectDetails() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.getProjectById(args.projectId).collect { project ->
                    project?.let { populateUI(it) }
                }
            }
        }
    }

    private fun populateUI(project: ProjectEntity) {
        binding.projectNameTextView.text = project.name
        binding.statusChip.text = project.status
        binding.descriptionTextView.text = project.description
        
        binding.budgetTextView.text = "${getString(R.string.budget)}: ${project.currency} ${project.budget}"
        binding.panchayatTextView.text = "${getString(R.string.panchayat)}: ${project.panchayat}"
        binding.contractorTextView.text = "${getString(R.string.contractor)}: ${project.contractor}"
        binding.datesTextView.text = "${project.startDate} - ${project.expectedCompletion}"
        
        binding.progressValueTextView.text = "${project.progress}%"

        // Animate progress bar
        ObjectAnimator.ofInt(binding.progressBar, "progress", 0, project.progress)
            .setDuration(1000)
            .start()

        // Setup ViewPager2 for images
        val images = listOf(project.beforePhotoUrl, project.afterPhotoUrl)
        val imageAdapter = ImageAdapter(images)
        binding.viewPager.adapter = imageAdapter
        
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.imageLabelTextView.text = if (position == 0) getString(R.string.before) else getString(R.string.after)
            }
        })

        // Share Feature
        binding.shareIcon.setOnClickListener {
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, "Check out this project: ${project.name} (${project.status}) - ${project.progress}% completed.")
                type = "text/plain"
            }
            startActivity(Intent.createChooser(shareIntent, getString(R.string.share)))
        }

        // Rating Feature
        binding.rateButton.setOnClickListener {
            showRatingDialog(project.id)
        }

        // Report Issue Feature
        binding.reportIssueButton.setOnClickListener {
            showReportIssueDialog(project.id)
        }
    }

    private fun showRatingDialog(projectId: Int) {
        val ratingBar = RatingBar(requireContext()).apply {
            numStars = 5
            stepSize = 1.0f
        }
        val layout = android.widget.LinearLayout(requireContext()).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(50, 40, 50, 10)
            addView(ratingBar)
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.rate_project))
            .setView(layout)
            .setPositiveButton(getString(R.string.submit)) { _, _ ->
                viewModel.saveRating(projectId, ratingBar.rating)
                Toast.makeText(requireContext(), getString(R.string.rating_saved), Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun showReportIssueDialog(projectId: Int) {
        val editText = EditText(requireContext()).apply {
            hint = getString(R.string.describe_issue)
            minLines = 3
        }
        val layout = android.widget.LinearLayout(requireContext()).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(50, 40, 50, 10)
            addView(editText)
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.report_issue))
            .setView(layout)
            .setPositiveButton(getString(R.string.submit)) { _, _ ->
                val description = editText.text.toString()
                if (description.isNotBlank()) {
                    viewModel.saveIssueReport(projectId, description)
                    Toast.makeText(requireContext(), getString(R.string.issue_reported_success), Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
