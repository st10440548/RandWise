package com.randwise.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.randwise.app.data.db.AppDatabase
import com.randwise.app.data.db.ExpenseDao
import com.randwise.app.data.db.UserDao
import com.randwise.app.data.model.Expense
import com.randwise.app.data.model.User
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented Room database tests for ExpenseDao.
 * These run on a real Android device or emulator using an in-memory database.
 * Author: RandWise
 * Reference: https://developer.android.com/training/data-storage/room/testing-db
 */
@RunWith(AndroidJUnit4::class)
class ExpenseDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var expenseDao: ExpenseDao
    private lateinit var userDao: UserDao
    private var testUserId = -1L

    @Before
    fun setup() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        // Use in-memory database so tests don't pollute real storage
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        expenseDao = db.expenseDao()
        userDao    = db.userDao()

        // Create a test user
        testUserId = userDao.insert(User(username = "testuser", passwordHash = "hash", displayName = "Test"))
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun insertAndRetrieveExpense() = runBlocking {
        val expense = Expense(
            userId      = testUserId,
            categoryId  = null,
            description = "Test grocery shop",
            dateMillis  = System.currentTimeMillis(),
            startTime   = "10:00",
            endTime     = "10:30",
            amountCents = 34500L
        )
        val id = expenseDao.insert(expense)
        assertTrue(id > 0)

        val fetched = expenseDao.getById(id)
        assertNotNull(fetched)
        assertEquals("Test grocery shop", fetched?.description)
        assertEquals(34500L, fetched?.amountCents)
    }

    @Test
    fun getTotalCentsForPeriod() = runBlocking {
        val now = System.currentTimeMillis()
        expenseDao.insert(Expense(userId=testUserId, categoryId=null, description="A",
            dateMillis=now, startTime="09:00", endTime="09:30", amountCents=10000L))
        expenseDao.insert(Expense(userId=testUserId, categoryId=null, description="B",
            dateMillis=now, startTime="10:00", endTime="10:30", amountCents=20000L))

        val total = expenseDao.getTotalCents(testUserId, now - 1000, now + 1000)
        assertEquals(30000L, total)
    }

    @Test
    fun deleteExpenseRemovesIt() = runBlocking {
        val expense = Expense(userId=testUserId, categoryId=null, description="Delete me",
            dateMillis=System.currentTimeMillis(), startTime="08:00", endTime="08:30", amountCents=5000L)
        val id = expenseDao.insert(expense)
        val fetched = expenseDao.getById(id)!!
        expenseDao.delete(fetched)

        val afterDelete = expenseDao.getById(id)
        assertNull(afterDelete)
    }

    @Test
    fun getByPeriodFiltersCorrectly() = runBlocking {
        val base   = 1_700_000_000_000L
        val inside = base + 100_000L
        val outside = base - 500_000_000L

        expenseDao.insert(Expense(userId=testUserId, categoryId=null, description="Inside",
            dateMillis=inside, startTime="08:00", endTime="08:30", amountCents=1000L))
        expenseDao.insert(Expense(userId=testUserId, categoryId=null, description="Outside",
            dateMillis=outside, startTime="08:00", endTime="08:30", amountCents=1000L))

        val results = expenseDao.getByPeriod(testUserId, base, base + 1_000_000L)
        assertEquals(1, results.size)
        assertEquals("Inside", results[0].description)
    }

    @Test
    fun updateExpenseChangesFields() = runBlocking {
        val expense = Expense(userId=testUserId, categoryId=null, description="Before",
            dateMillis=System.currentTimeMillis(), startTime="08:00", endTime="08:30", amountCents=5000L)
        val id = expenseDao.insert(expense)
        val fetched = expenseDao.getById(id)!!
        expenseDao.update(fetched.copy(description = "After", amountCents = 9999L))

        val updated = expenseDao.getById(id)
        assertEquals("After", updated?.description)
        assertEquals(9999L, updated?.amountCents)
    }
}
