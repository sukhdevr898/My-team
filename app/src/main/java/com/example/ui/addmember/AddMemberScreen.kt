package com.example.ui.addmember

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Member
import com.example.ui.theme.*
import com.example.viewmodel.MemberViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMemberScreen(
    viewModel: MemberViewModel,
    memberIdToEdit: Int? = null,
    onNavigateBack: () -> Unit,
    onMemberAdded: () -> Unit
) {
    val isEditMode = memberIdToEdit != null
    val context = LocalContext.current

    var memberIdStr by remember { mutableStateOf("") }
    var memberName by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }
    var remarks by remember { mutableStateOf("") }

    var editingMember by remember { mutableStateOf<Member?>(null) }

    LaunchedEffect(memberIdToEdit) {
        if (memberIdToEdit != null) {
            val member = viewModel.getMemberById(memberIdToEdit)
            if (member != null) {
                editingMember = member
                memberIdStr = member.memberId.toString()
                memberName = member.memberName
                mobileNumber = member.mobileNumber
                remarks = member.remarks
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Member" else "Add Member", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    PremiumTextField(
                        value = memberIdStr,
                        onValueChange = { memberIdStr = it },
                        label = "Member ID",
                        keyboardType = KeyboardType.Number,
                        enabled = !isEditMode,
                        isError = memberIdStr.isBlank()
                    )

                    PremiumTextField(
                        value = memberName,
                        onValueChange = { memberName = it },
                        label = "Member Name",
                        isError = memberName.isBlank()
                    )

                    PremiumTextField(
                        value = mobileNumber,
                        onValueChange = { mobileNumber = it },
                        label = "Mobile Number",
                        keyboardType = KeyboardType.Phone,
                        isError = mobileNumber.isBlank()
                    )

                    PremiumTextField(
                        value = remarks,
                        onValueChange = { remarks = it },
                        label = "Remarks (Optional)",
                        minLines = 3,
                        singleLine = false
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (!isEditMode) {
                            memberIdStr = ""
                            memberName = ""
                            mobileNumber = ""
                            remarks = ""
                        } else {
                            onNavigateBack()
                        }
                    },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    border = ButtonDefaults.outlinedButtonBorder(true).copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.surfaceVariant))
                ) {
                    Text(if (isEditMode) "Cancel" else "Reset Form", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        if (memberIdStr.isNotBlank() && memberName.isNotBlank() && mobileNumber.isNotBlank()) {
                            if (isEditMode && editingMember != null) {
                                viewModel.updateMember(
                                    editingMember!!.copy(
                                        memberName = memberName,
                                        mobileNumber = mobileNumber,
                                        remarks = remarks
                                    )
                                )
                                Toast.makeText(context, "✅ Member updated successfully", Toast.LENGTH_SHORT).show()
                                onMemberAdded()
                            } else {
                                viewModel.addMember(
                                    Member(
                                        memberId = memberIdStr,
                                        memberName = memberName,
                                        mobileNumber = mobileNumber,
                                        remarks = remarks
                                    )
                                )
                                Toast.makeText(context, "✅ Member added successfully", Toast.LENGTH_SHORT).show()
                                onMemberAdded()
                            }
                        } else {
                            Toast.makeText(context, "⚠️ Please fill all required fields", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Save Member", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PremiumTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true,
    isError: Boolean = false,
    minLines: Int = 1,
    singleLine: Boolean = true
) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            enabled = enabled,
            isError = isError,
            minLines = minLines,
            singleLine = singleLine,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.background,
                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color.Transparent,
                disabledBorderColor = Color.Transparent,
            )
        )
    }
}
