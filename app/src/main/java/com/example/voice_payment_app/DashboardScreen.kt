package com.example.voice_payment_app

import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavController
import java.util.Calendar


@Composable
fun DashboardScreen(navController: NavController, tts: TextToSpeech,  isTTSReady: Boolean, firstname: String?, pinCode: String?) {
    //logic

    var isSpeaking by remember { mutableStateOf(false) }
    val firstName = firstname
    val pinCode = pinCode

    fun getGreeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 0..11 -> "Good Morning"
            in 12..17 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }
    val greeting = getGreeting()

    LaunchedEffect(isTTSReady) {
        if (isTTSReady) {
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    isSpeaking = true
                }

                override fun onDone(utteranceId: String?) {
                    isSpeaking = false
                }

                override fun onError(utteranceId: String?) {
                    isSpeaking = false
                }
            })

            tts.speak("$greeting! What would you like to do today? Say 1 to make a transfer, 2 to check your balance, or 3 for other options.", TextToSpeech.QUEUE_FLUSH, null, "case_1")
        }
    }

    val context = LocalContext.current

    val speechHelper = remember { SpeechHelper(context) }
    var spokenText by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var currentStep by remember { mutableIntStateOf(1) }
    var pinSaid by remember { mutableStateOf("") }
    var accountNo by remember { mutableStateOf("") }
    var transferAmount by remember { mutableStateOf("") }

    //account no, say back name and bank, then ask to add a note
    //amount to send with remark - with remark not over
    // summary talkback - notification with balance

    speechHelper.onResult = { text ->
        spokenText = text

        when (currentStep) {
            1 -> {
                if (text.contains("one", ignoreCase = true) || text.contains("1")) {
                    tts.speak("Say the account number you want to send money to", TextToSpeech.QUEUE_FLUSH, null, "case_2")
                    currentStep = 2
                    isSpeaking = true
                }
                else if (text.contains("two", ignoreCase = true) || text.contains("2")) {
                    tts.speak("Your account balance is five thousand naira", TextToSpeech.QUEUE_FLUSH, null, "case_12")
                    currentStep = 9
                    isSpeaking = true
                } else {
                    tts.speak("Feature not available", TextToSpeech.QUEUE_FLUSH, null, "case_12")
                    currentStep = 9
                    isSpeaking = true
                }
            }
            2 -> {
                accountNo = text.replace("\\s".toRegex(), "")
                if (!(accountNo.length == 10 && accountNo.all { it.isDigit() })){
                    tts.speak("Recipient's Account Number must be ten digits, Please repeat again", TextToSpeech.QUEUE_FLUSH, null, "case_2")
                    isSpeaking = true
                } else {
                    tts.speak("We found the bank name GTBank and the account name Joshua Martins matching the account number you provided. Is this correct? Say 1 for Yes or 2 for No", TextToSpeech.QUEUE_FLUSH, null, "case_3")
                    currentStep = 3
                    isSpeaking = true
                }
            }
            3 -> {
                if (text.contains("one", ignoreCase = true) || text.contains("1")) {
                    tts.speak("Do you want to add a note or remark to this transfer? Say 1 for Yes, 2 for No.", TextToSpeech.QUEUE_FLUSH, null, "case_4")
                    currentStep = 4
                    isSpeaking = true
                }
                else if (text.contains("two", ignoreCase = true) || text.contains("2")) {
                    tts.speak("Please repeat the account number you want to send money to again", TextToSpeech.QUEUE_FLUSH, null, "case_2")
                    currentStep = 2
                    isSpeaking = true
                }
            }
            4 -> {
                if (text.contains("one", ignoreCase = true) || text.contains("1")) {
                    spokenText = ""
                    tts.speak("Please say the reason for this transfer", TextToSpeech.QUEUE_FLUSH, null, "case_5")
                    currentStep = 5
                    isSpeaking = true
                }
                else if (text.contains("two", ignoreCase = true) || text.contains("2")) {
                    tts.speak("How much would you like to send? Remember, you can only transfer up to five thousand naira per day.", TextToSpeech.QUEUE_FLUSH, null, "case_6")
                    currentStep = 6
                    isSpeaking = true
                }
            }
            5 -> {
                tts.speak("How much would you like to send? Remember, you can only transfer up to five thousand naira per day.", TextToSpeech.QUEUE_FLUSH, null, "case_6")
                currentStep = 6
                isSpeaking = true
            }
            6 -> {
                transferAmount = text
                val cleanText = transferAmount.replace(",", "").replace("naira", "", ignoreCase = true).trim()
                val amount = cleanText.toIntOrNull() ?: 0

                if (amount > 5000){
                    tts.speak("Transfer Amount cannot be greater than five thousand naira. Please say an amount between a hundred and five thousand naira ", TextToSpeech.QUEUE_FLUSH, null, "case_6")
                    isSpeaking = true
                }  else if (amount < 50){
                    tts.speak("Transfer Amount cannot be below than a hundred naira. Please say an amount between a hundred and five thousand naira ", TextToSpeech.QUEUE_FLUSH, null, "case_6")
                    isSpeaking = true
                }
                else {
                    tts.speak("Are you sure you want to transfer $transferAmount naira to Joshua Martins? Say 1 for Yes or 2 for No. ", TextToSpeech.QUEUE_FLUSH, null, "case_7")
                    currentStep = 7
                    isSpeaking = true
                }
            }
            7 -> {
                if (text.contains("one", ignoreCase = true) || text.contains("1")) {
                    tts.speak("Now, please place your finger on the sensor to verify your identity.", TextToSpeech.QUEUE_FLUSH, null, "case_8")
                    currentStep = 8
                    isSpeaking = true
                }
                else if (text.contains("two", ignoreCase = true) || text.contains("2")) {
                    tts.speak("Transfer cancelled", TextToSpeech.QUEUE_FLUSH, null, "case_12")
                    currentStep = 9
                }
            }
            8 -> {
                if (text.contains("one", ignoreCase = true) || text.contains("1")) {
                    tts.speak("What would you like to do? Say 1 to make a transfer, 2 to check your balance, or 3 for other options.", TextToSpeech.QUEUE_FLUSH, null, "case_1")
                    currentStep = 1
                    isSpeaking = true
                }
                else if (text.contains("two", ignoreCase = true) || text.contains("2")) {
                    tts.speak("Okay", TextToSpeech.QUEUE_FLUSH, null, "case_12")
                    currentStep = 9
                }
            }
            9 -> {
                spokenText = "Done"
            }
        }
    }

    speechHelper.onListeningStateChanged = { state ->
        isListening = state
    }

    val activity = context as? FragmentActivity // Safe cast
    var authenticationResult by remember { mutableStateOf("Not Authenticated") }

    tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {
        }

        override fun onDone(utteranceId: String?) {
            isSpeaking = false
            Handler(Looper.getMainLooper()).post {
                 if (utteranceId == "case_8"){
                    if (activity != null) {
                        if (isBiometricAvailable(activity)) {
                            showBiometricPrompt(
                                activity = activity,
                                onSuccess = {
                                    authenticationResult = "Authentication Succeeded!"
                                    tts.speak("You have successfully transferred $transferAmount naira to Joshua Martins, Do you want to do anything else? Say 1 for Yes or 2 for No.", TextToSpeech.QUEUE_FLUSH, null, "case_9")
                                },
                                onFailure = {
                                    authenticationResult = "Authentication Failed!"
                                    tts.speak("Fingerprint Authentication failed!", TextToSpeech.QUEUE_FLUSH, null, "case_8")
                                }
                            )
                        } else {
                            promptEnrollBiometric(activity)
                            authenticationResult = "Biometric not available or not configured."
                            tts.speak("Biometric not set up on this device!", TextToSpeech.QUEUE_FLUSH, null, "case_8")
                        }
                    }
                } else {
                     Handler(Looper.getMainLooper()).postDelayed({
                         tts.stop()
                         spokenText = ""
                         speechHelper.startListening()
                     }, 500)
                 }
            }

        }

        override fun onError(utteranceId: String?) {
            isSpeaking = false
        }
    })


    //design
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFFFF))
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceAround
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Image(
                painter = painterResource(id = R.drawable.gt_bank_logo),
                contentDescription = "GT Bank Logo",
                modifier = Modifier
                    .size(80.dp)
                    .padding(16.dp)
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.weight(1f)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Hello $firstName, $greeting",
                fontSize = 32.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black,
                textAlign = TextAlign.Center,
                lineHeight = 35.sp
            )

            Spacer(modifier = Modifier.height(48.dp))

            Card (
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .padding(start = 10.dp, end = 10.dp, top = 10.dp)
                    .border(
                        2.dp,
                        color = Color(if (isSpeaking) 0xFFFF9950 else if (isListening) 0xFF52AE60 else 0xFFD9D9D9),
                        shape = RoundedCornerShape(16.dp)
                    ),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = spokenText,
                        fontWeight = FontWeight.Normal,
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(0.8f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(
                            color = Color(if (isSpeaking) 0xFFFF9950 else if (isListening) 0xFF52AE60 else 0xFFD9D9D9),
                            shape = CircleShape
                        )
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (isSpeaking) "Speaking" else if (isListening) "Listening" else "Loading",
                    color = Color(0xFF7B7B7B),
                    fontSize = 12.sp,
                )
            }
        }



        DashboardRow()
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .padding(top = 7.dp),
                thickness = 1.dp,
                color = Color(0xFFD9D9D9)
            )
        }
    }
}

@Composable
fun DashboardRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Dashboard Screen",
            color = Color(0xFF7B7B7B),
            fontSize = 14.sp
        )

    }
}
