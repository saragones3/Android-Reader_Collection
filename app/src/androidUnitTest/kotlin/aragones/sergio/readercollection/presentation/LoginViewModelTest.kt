/*
 * Copyright (c) 2025 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 18/9/2025
 */

@file:OptIn(ExperimentalCoroutinesApi::class)
@file:Suppress("ktlint:standard:max-line-length")

package aragones.sergio.readercollection.presentation

import app.cash.turbine.test
import aragones.sergio.readercollection.data.BooksRepositoryImpl
import aragones.sergio.readercollection.data.SagasRepositoryImpl
import aragones.sergio.readercollection.data.UserRepositoryImpl
import aragones.sergio.readercollection.data.local.BooksLocalDataSource
import aragones.sergio.readercollection.data.local.SagasLocalDataSource
import aragones.sergio.readercollection.data.local.UserLocalDataSource
import aragones.sergio.readercollection.data.local.model.AuthData
import aragones.sergio.readercollection.data.local.model.UserData
import aragones.sergio.readercollection.data.remote.BooksRemoteDataSource
import aragones.sergio.readercollection.data.remote.ImageSearchRemoteDataSource
import aragones.sergio.readercollection.data.remote.SagasRemoteDataSource
import aragones.sergio.readercollection.data.remote.UserRemoteDataSource
import aragones.sergio.readercollection.data.remote.model.BookResponse
import aragones.sergio.readercollection.data.remote.model.SagaResponse
import aragones.sergio.readercollection.data.remote.model.UserResponse
import aragones.sergio.readercollection.domain.model.ErrorModel
import aragones.sergio.readercollection.domain.toDomain
import aragones.sergio.readercollection.presentation.login.LoginUiState
import aragones.sergio.readercollection.presentation.login.LoginViewModel
import aragones.sergio.readercollection.presentation.login.model.LoginFormState
import aragones.sergio.readercollection.presentation.utils.MainDispatcherRule
import com.aragones.sergio.util.Constants
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import reader_collection.app.generated.resources.Res
import reader_collection.app.generated.resources.error_server
import reader_collection.app.generated.resources.invalid_email
import reader_collection.app.generated.resources.invalid_password
import reader_collection.app.generated.resources.invalid_username
import reader_collection.app.generated.resources.wrong_credentials

class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val testUsername = "user"
    private val booksLocalDataSource: BooksLocalDataSource = mockk {
        every { retrieveRemoteConfigValues() } just Runs
    }
    private val booksRemoteDataSource: BooksRemoteDataSource = mockk()
    private val imageSearchRemoteDataSource: ImageSearchRemoteDataSource = mockk()
    private val sagasLocalDataSource: SagasLocalDataSource = mockk()
    private val sagasRemoteDataSource: SagasRemoteDataSource = mockk()
    private val userLocalDataSource: UserLocalDataSource = mockk {
        every { username } returns testUsername
        every { userData } returns UserData(testUsername, "", "")
    }
    private val userRemoteDataSource: UserRemoteDataSource = mockk()
    private val viewModel = LoginViewModel(
        BooksRepositoryImpl(
            booksLocalDataSource,
            booksRemoteDataSource,
            imageSearchRemoteDataSource,
            sagasLocalDataSource,
            mainDispatcherRule.testDispatcher,
        ),
        SagasRepositoryImpl(
            booksLocalDataSource,
            sagasLocalDataSource,
            sagasRemoteDataSource,
            mainDispatcherRule.testDispatcher,
        ),
        UserRepositoryImpl(
            userLocalDataSource,
            userRemoteDataSource,
            mainDispatcherRule.testDispatcher,
        ),
    )

    @Test
    fun `GIVEN empty email WHEN init THEN value in state is username`() = runTest {
        every { userLocalDataSource.userData } returns UserData(testUsername, "", "")

        val viewModel = LoginViewModel(
            BooksRepositoryImpl(
                booksLocalDataSource,
                booksRemoteDataSource,
                imageSearchRemoteDataSource,
                sagasLocalDataSource,
                mainDispatcherRule.testDispatcher,
            ),
            SagasRepositoryImpl(
                booksLocalDataSource,
                sagasLocalDataSource,
                sagasRemoteDataSource,
                mainDispatcherRule.testDispatcher,
            ),
            UserRepositoryImpl(
                userLocalDataSource,
                userRemoteDataSource,
                mainDispatcherRule.testDispatcher,
            ),
        )

        assertEquals(
            LoginUiState.empty().copy(
                username = testUsername,
            ),
            viewModel.state.value,
        )
    }

    @Test
    fun `GIVEN non empty email WHEN init THEN value in state is email`() = runTest {
        every { userLocalDataSource.userData } returns UserData(testUsername, "test@email.com", "")

        val viewModel = LoginViewModel(
            BooksRepositoryImpl(
                booksLocalDataSource,
                booksRemoteDataSource,
                imageSearchRemoteDataSource,
                sagasLocalDataSource,
                mainDispatcherRule.testDispatcher,
            ),
            SagasRepositoryImpl(
                booksLocalDataSource,
                sagasLocalDataSource,
                sagasRemoteDataSource,
                mainDispatcherRule.testDispatcher,
            ),
            UserRepositoryImpl(
                userLocalDataSource,
                userRemoteDataSource,
                mainDispatcherRule.testDispatcher,
            ),
        )

        assertEquals(
            LoginUiState.empty().copy(
                username = "test@email.com",
            ),
            viewModel.state.value,
        )
    }

    @Test
    fun `GIVEN valid username and password WHEN login THEN user config and books are loaded and true is returned`() =
        runTest {
            val password = "pass"
            val userId = "userId"
            val userData = UserData(testUsername, "", password)
            val authData = AuthData(userId)
            val isActive = true
            val books = listOf(BookResponse("1"), BookResponse("2"))
            val domainBooks = books.map { it.toDomain() }
            val sagas = listOf(SagaResponse("1", "name"))
            val domainSagas = sagas.map { it.toDomain() }
            val userResponse = UserResponse(id = userId, username = testUsername)
            coEvery {
                userRemoteDataSource.login(
                    testUsername,
                    password,
                )
            } returns Result.success(userResponse)
            every { userLocalDataSource.storeLoginData(userData, authData) } just Runs
            coEvery {
                userRemoteDataSource.isPublicProfileActive(testUsername)
            } returns Result.success(isActive)
            every { userLocalDataSource.storePublicProfile(isActive) } just Runs
            every { userLocalDataSource.userId } returns userId
            coEvery { booksRemoteDataSource.getBooks(userId) } returns Result.success(books)
            coEvery { booksLocalDataSource.insertBooks(domainBooks) } just Runs
            coEvery { sagasRemoteDataSource.getSagas(userId) } returns Result.success(sagas)
            coEvery { sagasLocalDataSource.insertSagas(domainSagas) } just Runs

            viewModel.loginSuccess.test {
                assertEquals(false, awaitItem())

                viewModel.login(testUsername, password)

                assertEquals(true, awaitItem())
            }

            verify { userLocalDataSource.userData }
            verify(exactly = 2) { userLocalDataSource.username }
            coVerify { userRemoteDataSource.login(testUsername, password) }
            verify { userLocalDataSource.storeLoginData(userData, authData) }
            coVerify { userRemoteDataSource.isPublicProfileActive(testUsername) }
            verify { userLocalDataSource.storePublicProfile(isActive) }
            verify { userLocalDataSource.userId }
            coVerify { booksRemoteDataSource.getBooks(userId) }
            coVerify { booksLocalDataSource.insertBooks(domainBooks) }
            coVerify { sagasRemoteDataSource.getSagas(userId) }
            coVerify { sagasLocalDataSource.insertSagas(domainSagas) }
            verify { booksLocalDataSource.retrieveRemoteConfigValues() }
            confirmVerified(
                booksLocalDataSource,
                booksRemoteDataSource,
                sagasLocalDataSource,
                sagasRemoteDataSource,
                userLocalDataSource,
                userRemoteDataSource,
            )
        }

    @Test
    fun `GIVEN load books failure response WHEN login THEN user config is loaded but then deleted and error is shown`() =
        runTest {
            val password = "pass"
            val userId = "userId"
            val userData = UserData(testUsername, "", password)
            val authData = AuthData(userId)
            val isActive = true
            val books = listOf(BookResponse("1"), BookResponse("2"))
            val domainBooks = books.map { it.toDomain() }
            val sagas = listOf(SagaResponse("1", "name"))
            val domainSagas = sagas.map { it.toDomain() }
            val exception = RuntimeException("Firestore error")
            val userResponse = UserResponse(id = userId, username = testUsername)
            coEvery {
                userRemoteDataSource.login(
                    testUsername,
                    password,
                )
            } returns Result.success(userResponse)
            every { userLocalDataSource.storeLoginData(userData, authData) } just Runs
            coEvery {
                userRemoteDataSource.isPublicProfileActive(testUsername)
            } returns Result.success(isActive)
            every { userLocalDataSource.storePublicProfile(isActive) } just Runs
            every { userLocalDataSource.userId } returns userId
            coEvery { booksRemoteDataSource.getBooks(userId) } returns Result.failure(exception)
            coEvery { booksLocalDataSource.insertBooks(domainBooks) } just Runs
            coEvery { sagasRemoteDataSource.getSagas(userId) } returns Result.success(sagas)
            coEvery { sagasLocalDataSource.insertSagas(domainSagas) } just Runs
            every { userLocalDataSource.logout() } just Runs
            every { userRemoteDataSource.logout() } just Runs

            viewModel.loginError.test {
                assertEquals(null, awaitItem())

                viewModel.login(testUsername, password)

                assertEquals(
                    ErrorModel(
                        Constants.EMPTY_VALUE,
                        Res.string.error_server,
                    ),
                    awaitItem(),
                )
            }

            verify { userLocalDataSource.userData }
            verify(exactly = 2) { userLocalDataSource.username }
            coVerify { userRemoteDataSource.login(testUsername, password) }
            verify { userLocalDataSource.storeLoginData(userData, authData) }
            coVerify { userRemoteDataSource.isPublicProfileActive(testUsername) }
            verify { userLocalDataSource.storePublicProfile(isActive) }
            verify { userLocalDataSource.userId }
            coVerify { booksRemoteDataSource.getBooks(userId) }
            coVerify(exactly = 0) { booksLocalDataSource.insertBooks(domainBooks) }
            coVerify { sagasRemoteDataSource.getSagas(userId) }
            coVerify { sagasLocalDataSource.insertSagas(domainSagas) }
            verify { userLocalDataSource.logout() }
            verify { userRemoteDataSource.logout() }
            verify { booksLocalDataSource.retrieveRemoteConfigValues() }
            confirmVerified(
                booksLocalDataSource,
                booksRemoteDataSource,
                sagasLocalDataSource,
                sagasRemoteDataSource,
                userLocalDataSource,
                userRemoteDataSource,
            )
        }

    @Test
    fun `GIVEN wrong username or password WHEN login THEN login data is not stored and error is shown`() =
        runTest {
            val password = "pass"
            val exception = RuntimeException("Firestore error")
            coEvery {
                userRemoteDataSource.login(
                    testUsername,
                    password,
                )
            } returns Result.failure(exception)

            viewModel.loginError.test {
                assertEquals(null, awaitItem())

                viewModel.login(testUsername, password)

                assertEquals(
                    ErrorModel(
                        Constants.EMPTY_VALUE,
                        Res.string.wrong_credentials,
                    ),
                    awaitItem(),
                )
            }

            verify { userLocalDataSource.userData }
            verify { userLocalDataSource.username }
            coVerify { userRemoteDataSource.login(testUsername, password) }
            verify(exactly = 0) { userLocalDataSource.storeLoginData(any(), any()) }
            coVerify(exactly = 0) { userRemoteDataSource.isPublicProfileActive(any()) }
            verify(exactly = 0) { userLocalDataSource.storePublicProfile(any()) }
            verify { booksLocalDataSource.retrieveRemoteConfigValues() }
            confirmVerified(
                booksLocalDataSource,
                booksRemoteDataSource,
                sagasLocalDataSource,
                sagasRemoteDataSource,
                userLocalDataSource,
                userRemoteDataSource,
            )
        }

    @Test
    fun `GIVEN valid username and password WHEN loginDataChanged THEN state updates with data valid true`() {
        assertEquals(
            LoginFormState(),
            viewModel.state.value.formState,
        )

        viewModel.loginDataChanged("username", "password")

        assertEquals(
            LoginFormState(
                usernameError = null,
                passwordError = null,
                isDataValid = true,
            ),
            viewModel.state.value.formState,
        )
    }

    @Test
    fun `GIVEN valid email and password WHEN loginDataChanged THEN state updates with data valid true`() {
        viewModel.loginDataChanged("test@email.com", "password")

        assertEquals(
            LoginFormState(
                usernameError = null,
                passwordError = null,
                isDataValid = true,
            ),
            viewModel.state.value.formState,
        )
    }

    @Test
    fun `GIVEN invalid username WHEN loginDataChanged THEN state updates with data valid false and username error`() {
        assertEquals(
            LoginFormState(),
            viewModel.state.value.formState,
        )

        viewModel.loginDataChanged("", "password")

        assertEquals(
            LoginFormState(
                usernameError = Res.string.invalid_username,
                passwordError = null,
                isDataValid = false,
            ),
            viewModel.state.value.formState,
        )
    }

    @Test
    fun `GIVEN invalid email WHEN loginDataChanged THEN state updates with data valid false and email error`() {
        assertEquals(
            LoginFormState(),
            viewModel.state.value.formState,
        )

        viewModel.loginDataChanged("email@", "password")

        assertEquals(
            LoginFormState(
                usernameError = Res.string.invalid_email,
                passwordError = null,
                isDataValid = false,
            ),
            viewModel.state.value.formState,
        )
    }

    @Test
    fun `GIVEN invalid password WHEN loginDataChanged THEN state updates with data valid false and password error`() {
        assertEquals(
            LoginFormState(),
            viewModel.state.value.formState,
        )

        viewModel.loginDataChanged("username", "pass")

        assertEquals(
            LoginFormState(
                usernameError = null,
                passwordError = Res.string.invalid_password,
                isDataValid = false,
            ),
            viewModel.state.value.formState,
        )
    }

    @Test
    fun `GIVEN invalid username and password WHEN loginDataChanged THEN state updates with data valid false and username and password errors`() {
        assertEquals(
            LoginFormState(),
            viewModel.state.value.formState,
        )

        viewModel.loginDataChanged("", "pass")

        assertEquals(
            LoginFormState(
                usernameError = Res.string.invalid_username,
                passwordError = Res.string.invalid_password,
                isDataValid = false,
            ),
            viewModel.state.value.formState,
        )
    }

    @Test
    fun `GIVEN error dialog shown WHEN closeDialogs THEN error dialog is reset`() = runTest {
        val password = "pass"
        val exception = RuntimeException("Firestore error")
        coEvery {
            userRemoteDataSource.login(
                testUsername,
                password,
            )
        } returns Result.failure(exception)

        viewModel.loginError.test {
            assertEquals(null, awaitItem())
            viewModel.login(testUsername, password)
            assertEquals(
                ErrorModel(
                    Constants.EMPTY_VALUE,
                    Res.string.wrong_credentials,
                ),
                awaitItem(),
            )

            viewModel.closeDialogs()

            assertEquals(null, awaitItem())
        }
    }

    @Test
    fun `GIVEN no dialog shown WHEN closeDialogs THEN do nothing`() = runTest {
        viewModel.loginError.test {
            assertEquals(null, awaitItem())

            viewModel.closeDialogs()

            expectNoEvents()
        }
    }
}