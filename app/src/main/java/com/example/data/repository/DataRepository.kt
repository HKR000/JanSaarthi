package com.example.data.repository

import com.example.data.local.Institution
import com.example.data.local.InstitutionDao
import com.example.data.local.Opportunity
import com.example.data.local.OpportunityDao
import kotlinx.coroutines.flow.Flow

class DataRepository(
    private val opportunityDao: OpportunityDao,
    private val institutionDao: InstitutionDao
) {
    val allOpportunities: Flow<List<Opportunity>> = opportunityDao.getAllOpportunities()
    val savedOpportunities: Flow<List<Opportunity>> = opportunityDao.getSavedOpportunities()
    val allInstitutions: Flow<List<Institution>> = institutionDao.getAllInstitutions()

    suspend fun populateDemoDataIfNeeded() {
        // Prepopulate with some fake data for MVP
        val opps = listOf(
            Opportunity(
                title = "PM-Kisan Samman Nidhi",
                description = "₹6000 per year for eligible farmers.",
                category = "Agriculture",
                type = "Scheme",
                isOfficial = true,
                eligibilityStatus = "Likely Eligible",
                potentialBenefit = "₹6000/year",
                deadline = "Rolling",
                source = "pmkisan.gov.in",
                reason = "You are a farmer in Uttar Pradesh."
            ),
            Opportunity(
                title = "Sell Wheat at Mandi",
                description = "Mandi price for Wheat is currently ₹2,420/quintal.",
                category = "Agriculture",
                type = "Market",
                isOfficial = true,
                eligibilityStatus = "Eligible",
                potentialBenefit = "₹2,420/quintal",
                deadline = "Today",
                source = "eNAM",
                reason = "You grow wheat and this mandi is 8km away."
            ),
            Opportunity(
                title = "Tractor Subsidy (UP)",
                description = "Up to 50% subsidy on new tractors.",
                category = "Government Benefits",
                type = "Subsidy",
                isOfficial = true,
                eligibilityStatus = "Cannot determine",
                potentialBenefit = "Up to ₹2,50,000",
                deadline = "31 Mar 2027",
                source = "upagriculture.com",
                reason = "You indicated a goal to buy machinery, but need to provide land records."
            )
        )
        opportunityDao.insertOpportunities(opps)

        val insts = listOf(
            Institution(
                name = "Common Service Centre (CSC)",
                type = "CSC",
                distance = "4.2 km",
                canHelpWith = "Government applications, certificates, schemes"
            ),
            Institution(
                name = "State Bank of India",
                type = "Bank",
                distance = "5 km",
                canHelpWith = "Kisan Credit Card, Loans, Savings"
            ),
            Institution(
                name = "Krishi Vigyan Kendra",
                type = "KVK",
                distance = "12 km",
                canHelpWith = "Soil testing, training, crop advice"
            )
        )
        institutionDao.insertInstitutions(insts)
    }
    
    suspend fun toggleSaved(id: Int, isSaved: Boolean) {
        opportunityDao.updateSavedStatus(id, isSaved)
    }
}
