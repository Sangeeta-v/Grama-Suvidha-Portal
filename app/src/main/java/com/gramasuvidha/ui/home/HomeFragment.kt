package com.gramasuvidha.ui.home

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.gramasuvidha.GramaSuvidhaApp
import com.gramasuvidha.R
import com.gramasuvidha.adapters.ProjectAdapter
import com.gramasuvidha.databinding.FragmentHomeBinding
import com.gramasuvidha.utils.LocaleHelper
import com.gramasuvidha.viewmodel.ProjectViewModel
import com.gramasuvidha.viewmodel.ProjectViewModelFactory
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProjectViewModel by viewModels {
        ProjectViewModelFactory((requireActivity().application as GramaSuvidhaApp).repository)
    }

    private lateinit var adapter: ProjectAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupListeners()
        observeData()
    }

    private fun setupRecyclerView() {
        adapter = ProjectAdapter { projectId ->
            val action = HomeFragmentDirections.actionHomeFragmentToDetailFragment(projectId)
            findNavController().navigate(action)
        }
        binding.recyclerView.adapter = adapter
    }

    private fun setupListeners() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.refreshData()
            binding.swipeRefreshLayout.isRefreshing = false
        }

        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.setSearchQuery(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.filterChipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                val status = when (checkedIds[0]) {
                    R.id.chipOngoing -> "Ongoing"
                    R.id.chipCompleted -> "Completed"
                    R.id.chipDelayed -> "Delayed"
                    else -> "All"
                }
                viewModel.setFilterStatus(status)
            }
        }

        binding.languageToggle.setOnClickListener {
            val currentLang = LocaleHelper.getLanguage(requireContext())
            val newLang = if (currentLang == "kn") "en" else "kn"
            LocaleHelper.setLocale(requireContext(), newLang)
            requireActivity().recreate()
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.projects.collect { projects ->
                    adapter.submitList(projects)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
