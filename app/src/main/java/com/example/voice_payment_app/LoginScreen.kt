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


@Composable
fun LoginScreen(navController: NavController, tts: TextToSpeech,  isTTSReady: Boolean, firstname: String?, pinCode: String?) {
    //logic

    var isSpeaking by remember { mutableStateOf(false) }
    val firstName = firstname
    val pinCode = pinCode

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

            tts.speak("Welcome Back $firstName, Please Place your finger on the sensor to verify your identity", TextToSpeech.QUEUE_FLUSH, null, "case_1")
        }
    }

    val context = LocalContext.current

    val speechHelper = remember { SpeechHelper(context) }
    var spokenText by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var currentStep by remember { mutableIntStateOf(1) }
    var pinSaid by remember { mutableStateOf("") }

    speechHelper.onResult = { text ->
        spokenText = text

        when (currentStep) {
            1 -> {
                 pinSaid = text
                 if (pinSaid.isBlank()){
                     tts.speak("We didn't get any input for your pin, Please repeat pin again", TextToSpeech.QUEUE_FLUSH, null, "case_2")
                     isSpeaking = true
                 }
                 else if (pinSaid != pinCode){
                     tts.speak("Pin Code is incorrect, Please repeat again", TextToSpeech.QUEUE_FLUSH, null, "case_2")
                     isSpeaking = true
                 } else {
                     tts.speak("Login Successful", TextToSpeech.QUEUE_FLUSH, null, "case_3")
                     isSpeaking = true
                 }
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
                 if (utteranceId == "case_1"){
                    if (activity != null) {
                        if (isBiometricAvailable(activity)) {
                            showBiometricPrompt(
                                activity = activity,
                                onSuccess = {
                                    authenticationResult = "Authentication Succeeded!"
                                    tts.speak("Login Successful", TextToSpeech.QUEUE_FLUSH, null, "case_3")
                                },
                                onFailure = {
                                    authenticationResult = "Authentication Failed!"
                                    tts.speak("Fingerprint Verification failed, Please say your pin code!", TextToSpeech.QUEUE_FLUSH, null, "case_2")
                                }
                            )
                        } else {
                            promptEnrollBiometric(activity)
                            authenticationResult = "Biometric not available or not configured."
                            tts.speak("Biometric not set up on this device , Please say your pin code!", TextToSpeech.QUEUE_FLUSH, null, "case_2")
                        }
                    }
                }
                else if (utteranceId == "case_3"){
                    navController.navigate("dashboard/$firstName/$pinCode")
                }
                else if (utteranceId == "case_2") {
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
                text = "Log in Back into your Account",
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



        LoginRow()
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
fun LoginRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Login Screen",
            color = Color(0xFF7B7B7B),
            fontSize = 14.sp
        )

    }
}
