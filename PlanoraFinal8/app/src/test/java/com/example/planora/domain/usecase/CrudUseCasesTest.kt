package com.example.planora.domain.usecase

import com.example.planora.domain.model.*
import com.example.planora.domain.repository.PlanRepository
import com.example.planora.domain.repository.SubtaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class CrudUseCasesTest {
    @Test fun create_get_update_delete_plan_delegate_correctly() = runTest {
        val repository = FakePlanRepository()
        val original = samplePlan()
        val id = CreatePlanUseCase(repository)(original)
        assertEquals(1L, id)
        assertEquals("Plan", GetPlanUseCase(repository)(id)?.title)

        UpdatePlanUseCase(repository)(original.copy(id = id, title = "Updated"))
        assertEquals("Updated", GetPlanUseCase(repository)(id)?.title)

        DeletePlanUseCase(repository)(id)
        assertNull(GetPlanUseCase(repository)(id))
    }

    @Test fun add_and_toggle_subtask_delegate_correctly() = runTest {
        val repository = FakeSubtaskRepository()
        val id = AddSubtaskUseCase(repository)(Subtask(planId = 7, title = "Read"))
        assertEquals(1L, id)
        assertFalse(repository.items.single().isCompleted)
        ToggleSubtaskUseCase(repository)(id)
        assertTrue(repository.items.single().isCompleted)
    }

    private fun samplePlan() = Plan(type = PlanType.STUDY, title = "Plan", priority = Priority.HIGH)
}

private class FakePlanRepository : PlanRepository {
    private val plans = linkedMapOf<Long, Plan>()
    private var nextId = 1L
    override fun observePlans(): Flow<List<Plan>> = flowOf(plans.values.toList())
    override fun observePlansByType(type: PlanType): Flow<List<Plan>> = flowOf(plans.values.filter { it.type == type })
    override fun observePlanDetails(planId: Long): Flow<PlanDetails?> = flowOf(null)
    override suspend fun getPlan(planId: Long): Plan? = plans[planId]
    override suspend fun createPlan(plan: Plan): Long = nextId.also { plans[it] = plan.copy(id = it); nextId++ }
    override suspend fun updatePlan(plan: Plan) { plans[plan.id] = plan }
    override suspend fun deletePlan(planId: Long) { plans.remove(planId) }
}

private class FakeSubtaskRepository : SubtaskRepository {
    val items = mutableListOf<Subtask>()
    private var nextId = 1L
    override fun observeSubtasks(planId: Long): Flow<List<Subtask>> = flowOf(items.filter { it.planId == planId })
    override fun observeAllSubtasks(): Flow<List<Subtask>> = flowOf(items)
    override suspend fun addSubtask(subtask: Subtask): Long = nextId.also { items += subtask.copy(id = it); nextId++ }
    override suspend fun updateSubtask(subtask: Subtask) { items.replaceAll { if (it.id == subtask.id) subtask else it } }
    override suspend fun deleteSubtask(subtask: Subtask) { items.removeAll { it.id == subtask.id } }
    override suspend fun toggleSubtask(subtaskId: Long) { items.replaceAll { if (it.id == subtaskId) it.copy(isCompleted = !it.isCompleted) else it } }
}
