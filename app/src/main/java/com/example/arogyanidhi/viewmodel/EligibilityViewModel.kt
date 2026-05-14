package com.example.arogyanidhi.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.arogyanidhi.data.Hospital
import com.example.arogyanidhi.data.Scheme
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ArogyaViewModel : ViewModel() {
    private val _eligibleSchemes = MutableStateFlow<List<Scheme>>(emptyList())
    val eligibleSchemes: StateFlow<List<Scheme>> = _eligibleSchemes

    private val _allHospitals = MutableStateFlow<List<Hospital>>(emptyList())
    private val _filteredHospitals = MutableStateFlow<List<Hospital>>(emptyList())
    val filteredHospitals: StateFlow<List<Hospital>> = _filteredHospitals

    private val _districts = MutableStateFlow<List<String>>(emptyList())
    val districts: StateFlow<List<String>> = _districts

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _filterByEligible = MutableStateFlow(false)
    val filterByEligible: StateFlow<Boolean> = _filterByEligible

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    // Quiz State (moved here to persist across screen switches)
    var quizStep by mutableIntStateOf(1)
    var incomeInput by mutableStateOf("")
    var hasBPL by mutableStateOf(false)
    var hasSenior by mutableStateOf(false)
    var hasDisability by mutableStateOf(false)
    var occupation by mutableStateOf("")

    fun loadData(context: Context) {
        if (_allHospitals.value.isNotEmpty()) return // Already loaded
        
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Load Hospitals
                val hospitalsJson = context.assets.open("hospitals.json").bufferedReader().use { it.readText() }
                val hospitalListType = object : TypeToken<List<Hospital>>() {}.type
                val hospitals: List<Hospital> = Gson().fromJson(hospitalsJson, hospitalListType)
                _allHospitals.value = hospitals
                _filteredHospitals.value = hospitals
                _districts.value = hospitals.map { it.district }.distinct().sorted()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun checkEligibility(context: Context) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val schemesJson = context.assets.open("schemes.json").bufferedReader().use { it.readText() }
                val listType = object : TypeToken<List<Scheme>>() {}.type
                val allSchemes: List<Scheme> = Gson().fromJson(schemesJson, listType)

                val income = incomeInput.toIntOrNull() ?: 0

                _eligibleSchemes.value = allSchemes.filter { scheme ->
                    val incomeCheck = if (scheme.incomeLimit == 0) true else income <= scheme.incomeLimit
                    val bplCheck = if (scheme.needsBPL) hasBPL else true
                    
                    val demographicCheck = when {
                        scheme.name.contains("Senior") -> hasSenior
                        else -> true
                    }
                    
                    incomeCheck && bplCheck && demographicCheck
                }
                
                // If we found schemes, we might want to default the hospital filter to "Eligible Only"
                if (_eligibleSchemes.value.isNotEmpty()) {
                    _filterByEligible.value = true
                }
                applyFilters()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resetQuiz() {
        quizStep = 1
        incomeInput = ""
        hasBPL = false
        hasSenior = false
        hasDisability = false
        occupation = ""
        _eligibleSchemes.value = emptyList()
        _filterByEligible.value = false
        applyFilters()
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        applyFilters()
    }

    fun toggleEligibleFilter(onlyEligible: Boolean) {
        _filterByEligible.value = onlyEligible
        applyFilters()
    }

    private fun applyFilters() {
        val query = _searchQuery.value
        val onlyEligible = _filterByEligible.value
        val eligibleNames = _eligibleSchemes.value.map { it.name }

        _filteredHospitals.value = _allHospitals.value.filter { hospital ->
            val matchesSearch = query.isEmpty() || 
                hospital.district.contains(query, ignoreCase = true) || 
                hospital.name.contains(query, ignoreCase = true)
            
            val matchesEligibility = if (onlyEligible && eligibleNames.isNotEmpty()) {
                hospital.schemesAccepted.any { it in eligibleNames }
            } else {
                true
            }

            matchesSearch && matchesEligibility
        }
    }
}