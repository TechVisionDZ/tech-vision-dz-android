package com.techvisiondz.app.feature.auth

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.techvisiondz.app.R
import com.techvisiondz.app.core.ui.harmony.HarmonySurface
import com.techvisiondz.app.core.ui.harmony.HarmonyTheme
import com.techvisiondz.app.core.ui.harmony.HarmonyTokens
import java.util.Locale

private val ALL_COUNTRY_CODES = listOf(
    "AD", "AF", "AG", "AL", "AM", "AO", "AR", "AT", "AU", "AZ",
    "BA", "BB", "BD", "BE", "BF", "BG", "BH", "BI", "BJ", "BN", "BO", "BR", "BS", "BT", "BW", "BY", "BZ",
    "CA", "CD", "CF", "CG", "CH", "CI", "CL", "CM", "CN", "CO", "CR", "CU", "CV", "CY", "CZ",
    "DE", "DJ", "DK", "DM", "DO", "DZ",
    "EC", "EE", "EG", "ER", "ES", "ET",
    "FI", "FJ", "FM", "FR",
    "GA", "GB", "GD", "GE", "GH", "GM", "GN", "GQ", "GR", "GT", "GW", "GY",
    "HN", "HR", "HT", "HU",
    "ID", "IE", "IN", "IQ", "IR", "IS", "IT",
    "JM", "JO", "JP",
    "KE", "KG", "KH", "KI", "KM", "KN", "KR", "KW", "KZ",
    "LA", "LB", "LC", "LI", "LK", "LR", "LS", "LT", "LU", "LV", "LY",
    "MC", "MD", "ME", "MG", "MH", "MK", "ML", "MM", "MN", "MR", "MT", "MU", "MV", "MW", "MX", "MY", "MZ",
    "NA", "NE", "NG", "NI", "NL", "NO", "NP", "NR", "NZ",
    "OM",
    "PA", "PE", "PG", "PH", "PK", "PL", "PS",
    "PT", "PW", "PY",
    "QA",
    "RO", "RS", "RU", "RW",
    "SA", "SB", "SC", "SD", "SE", "SG", "SI", "SK", "SL", "SM", "SN", "SO", "SR", "SS", "ST", "SV", "SY",
    "SZ",
    "TD", "TG", "TH", "TJ", "TL", "TM", "TN", "TO", "TR", "TT", "TV", "TZ",
    "UA", "UG", "US", "UY", "UZ",
    "VA", "VC", "VE", "VN",
    "WS",
    "YE",
    "ZA", "ZM", "ZW"
    // Excluded: IL, AE, MA, EH. Included: PS.
)

fun getCountryLocalizedName(code: String): String {
    val currentLocale = Locale.getDefault()
    val resolved = Locale.Builder().setLanguage(currentLocale.language).setRegion(code).build().displayCountry
    if (resolved.isNotBlank()) return resolved
    return Locale("", code).displayCountry.ifBlank { code }
}

@Composable
fun SignUpScreen(
    viewModel: SignUpViewModel,
    onBackToSignInClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.signUpSucceeded) {
        AuthScreen(
            title = stringResource(R.string.auth_sign_up_confirmation_title),
            subtitle = stringResource(
                R.string.auth_sign_up_confirmation_message,
                uiState.signedUpEmail,
            ),
        ) {
            AuthLinkAction(
                label = stringResource(R.string.auth_back_to_sign_in),
                onClick = onBackToSignInClick,
                modifier = Modifier.testTag("sign_up_success"),
            )
        }
        return
    }

    val context = LocalContext.current
    val showDatePicker = {
        val calendar = java.util.Calendar.getInstance()
        val initialYear = calendar.get(java.util.Calendar.YEAR) - 18
        val initialMonth = calendar.get(java.util.Calendar.MONTH)
        val initialDay = calendar.get(java.util.Calendar.DAY_OF_MONTH)
        android.app.DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val formatted = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
                viewModel.onDateOfBirthChange(formatted)
            },
            initialYear,
            initialMonth,
            initialDay,
        ).apply {
            datePicker.maxDate = System.currentTimeMillis()
        }.show()
    }

    val avatarLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes()
                inputStream?.close()
                if (bytes != null) {
                    if (bytes.size > 2 * 1024 * 1024) {
                        viewModel.onAvatarError(FieldError.AvatarTooLarge)
                    } else {
                        viewModel.onAvatarSelected(uri, bytes, "avatar.png")
                    }
                }
            } catch (e: Exception) {
                viewModel.onAvatarError(FieldError.InvalidAvatar)
            }
        }
    }

    var showCountryDialog by remember { mutableStateOf(false) }
    var countrySearchQuery by remember { mutableStateOf("") }

    AuthScreen(
        title = stringResource(R.string.auth_sign_up_title),
        subtitle = stringResource(R.string.auth_sign_up_subtitle),
    ) {
        AuthFormError(error = uiState.authError)

        // Profile picture picker section
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(HarmonyTokens.Spacing.SM),
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(HarmonyTheme.colors.surfaceVariant)
                    .clickable {
                        avatarLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                if (uiState.avatarUri != null) {
                    AsyncImage(
                        model = uiState.avatarUri,
                        contentDescription = stringResource(R.string.auth_profile_picture),
                        modifier = Modifier.fillMaxWidth().height(80.dp),
                    )
                } else {
                    BasicText(
                        text = "📷",
                        style = HarmonyTheme.typography.titleLarge,
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(HarmonyTokens.Spacing.MD),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AuthLinkAction(
                    label = stringResource(if (uiState.avatarUri != null) R.string.auth_avatar_change else R.string.auth_avatar_select),
                    onClick = {
                        avatarLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.weight(1f),
                )
                if (uiState.avatarUri != null) {
                    AuthLinkAction(
                        label = stringResource(R.string.auth_avatar_remove),
                        onClick = viewModel::onAvatarRemoved,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            uiState.avatarError?.let { err ->
                BasicText(
                    text = stringResource(err.messageRes),
                    style = HarmonyTheme.typography.bodySmall.copy(color = HarmonyTheme.colors.error),
                )
            }
        }

        AuthField(
            value = uiState.displayName,
            onValueChange = viewModel::onDisplayNameChange,
            label = stringResource(R.string.auth_display_name),
            errorMessage = uiState.displayNameError,
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Next,
            modifier = Modifier.testTag("sign_up_display_name"),
        )
        AuthField(
            value = uiState.email,
            onValueChange = viewModel::onEmailChange,
            label = stringResource(R.string.auth_email),
            errorMessage = uiState.emailError,
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            modifier = Modifier.testTag("sign_up_email"),
        )
        AuthField(
            value = uiState.password,
            onValueChange = viewModel::onPasswordChange,
            label = stringResource(R.string.auth_password),
            errorMessage = uiState.passwordError,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Next,
            isPassword = true,
            modifier = Modifier.testTag("sign_up_password"),
        )
        AuthField(
            value = uiState.confirmPassword,
            onValueChange = viewModel::onConfirmPasswordChange,
            label = stringResource(R.string.auth_confirm_password),
            errorMessage = uiState.confirmPasswordError,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Next,
            isPassword = true,
            modifier = Modifier.testTag("sign_up_confirm_password"),
        )

        // Gender selector
        Column(modifier = Modifier.fillMaxWidth()) {
            BasicText(
                text = stringResource(R.string.auth_gender),
                style = HarmonyTheme.typography.labelLarge.copy(color = HarmonyTheme.colors.onSurfaceVariant),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(HarmonyTokens.Spacing.SM),
            ) {
                val genders = listOf("Male", "Female", "Other")
                genders.forEach { g ->
                    val selected = uiState.gender.equals(g, ignoreCase = true)
                    HarmonySurface(
                        onClick = { viewModel.onGenderChange(g) },
                        shape = HarmonyTheme.shapes.medium,
                        color = if (selected) HarmonyTheme.colors.primary.copy(alpha = 0.15f) else HarmonyTheme.colors.glassFill,
                        border = BorderStroke(
                            1.dp,
                            if (selected) HarmonyTheme.colors.primary else HarmonyTheme.colors.glassStroke,
                        ),
                        modifier = Modifier.weight(1f).height(44.dp),
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            BasicText(
                                text = g,
                                style = HarmonyTheme.typography.labelMedium.copy(
                                    color = if (selected) HarmonyTheme.colors.primary else HarmonyTheme.colors.onSurface,
                                ),
                            )
                        }
                    }
                }
            }
        }

        // Country selector field
        AuthDateField(
            value = getCountryLocalizedName(uiState.country),
            onClick = {
                countrySearchQuery = ""
                showCountryDialog = true
            },
            label = stringResource(R.string.auth_country),
            errorMessage = uiState.countryError,
            modifier = Modifier.testTag("sign_up_country"),
        )

        if (showCountryDialog) {
            androidx.compose.ui.window.Dialog(onDismissRequest = { showCountryDialog = false }) {
                HarmonySurface(
                    shape = HarmonyTheme.shapes.large,
                    color = HarmonyTheme.colors.surface,
                    modifier = Modifier.fillMaxWidth().padding(HarmonyTokens.Spacing.MD),
                ) {
                    Column(
                        modifier = Modifier.padding(HarmonyTokens.Spacing.MD),
                        verticalArrangement = Arrangement.spacedBy(HarmonyTokens.Spacing.SM),
                    ) {
                        BasicText(
                            text = stringResource(R.string.auth_country),
                            style = HarmonyTheme.typography.titleMedium.copy(color = HarmonyTheme.colors.onSurface),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        AuthField(
                            value = countrySearchQuery,
                            onValueChange = { countrySearchQuery = it },
                            label = stringResource(R.string.search),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val filteredCountries = remember(countrySearchQuery) {
                            ALL_COUNTRY_CODES.map { code ->
                                code to getCountryLocalizedName(code)
                            }.filter { (code, name) ->
                                countrySearchQuery.isBlank() ||
                                    name.contains(countrySearchQuery, ignoreCase = true) ||
                                    code.contains(countrySearchQuery, ignoreCase = true)
                            }.sortedBy { it.second }
                        }
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 350.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            items(filteredCountries.size) { index ->
                                val (code, name) = filteredCountries[index]
                                val selected = uiState.country == code
                                HarmonySurface(
                                    onClick = {
                                        viewModel.onCountryChange(code)
                                        showCountryDialog = false
                                    },
                                    shape = HarmonyTheme.shapes.small,
                                    color = if (selected) HarmonyTheme.colors.primary.copy(alpha = 0.15f) else Color.Transparent,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Box(modifier = Modifier.fillMaxWidth().padding(HarmonyTokens.Spacing.MD)) {
                                        BasicText(
                                            text = name,
                                            style = HarmonyTheme.typography.bodyMedium.copy(color = HarmonyTheme.colors.onSurface),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        AuthDateField(
            value = uiState.dateOfBirth,
            onClick = showDatePicker,
            label = stringResource(R.string.auth_date_of_birth),
            errorMessage = uiState.dateOfBirthError,
            modifier = Modifier.testTag("sign_up_dob"),
        )

        AuthPrimaryButton(
            text = stringResource(R.string.auth_sign_up),
            onClick = viewModel::signUp,
            isLoading = uiState.isLoading,
            loadingContentDescription = stringResource(R.string.auth_sign_up_loading),
            modifier = Modifier.testTag("sign_up_submit"),
        )
        AuthLinkAction(
            label = stringResource(R.string.auth_have_account),
            onClick = onBackToSignInClick,
            modifier = Modifier.testTag("sign_up_back_to_sign_in"),
        )
    }
}
