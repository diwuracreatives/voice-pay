//package com.example.voice_payment_app
//import android.annotation.SuppressLint
//import android.os.Handler
//import android.os.Looper
//import android.speech.tts.TextToSpeech
//import android.speech.tts.UtteranceProgressListener
//
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.background
//import androidx.compose.foundation.border
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material3.Card
//import androidx.compose.material3.CardDefaults
//import androidx.compose.material3.HorizontalDivider
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableIntStateOf
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.res.painterResource
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.fragment.app.FragmentActivity
//import androidx.navigation.NavController
//
//
//@Composable
//fun RegisterScreen(navController: NavController, tts: TextToSpeech,  isTTSReady: Boolean) {
//
//    //logic
//
//    var isSpeaking by remember { mutableStateOf(false) }
//
//    LaunchedEffect(isTTSReady) {
//        if (isTTSReady) {
//            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
//                override fun onStart(utteranceId: String?) {
//                    isSpeaking = true
//                }
//
//                override fun onDone(utteranceId: String?) {
//                    isSpeaking = false
//                }
//
//                override fun onError(utteranceId: String?) {
//                    isSpeaking = false
//                }
//            })
//
//            tts.speak("Firstly, What name should we call you", TextToSpeech.QUEUE_FLUSH, null, "case_1")
//        }
//    }
//
//    val context = LocalContext.current
//
//    val speechHelper = remember { SpeechHelper(context) }
//    var spokenText by remember { mutableStateOf("") }
//    var isListening by remember { mutableStateOf(false) }
//    var currentStep by remember { mutableIntStateOf(1) }
//
//    var firstName by remember { mutableStateOf("") }
//    var accountNo by remember { mutableStateOf("") }
//    var pinCode by remember { mutableStateOf("") }
//    var dayOfMonth by remember { mutableStateOf("") }
//    var monthOfBirth by remember { mutableStateOf("") }
//    var yearOfBirth by remember { mutableStateOf("") }
//
//    speechHelper.onResult = { text ->
//       spokenText = text
//
//        when (currentStep) {
//            1 -> {
//                firstName = text
//                if (firstName.isBlank()){
//                    tts.speak("We didn't get any input for your name, Please repeat your name again", TextToSpeech.QUEUE_FLUSH, null, "case_1")
//                } else {
//                    tts.speak("Okay $firstName Now, Say your 10 digit account number", TextToSpeech.QUEUE_FLUSH, null, "case_2")
//                    currentStep = 2
//                }
//            }
//            2 -> {
//                accountNo = text.replace("\\s".toRegex(), "")
//                if (!(accountNo.length == 10 && accountNo.all { it.isDigit() })){
//                    tts.speak("Your Account Number must be ten digits, Please repeat again", TextToSpeech.QUEUE_FLUSH, null, "case_2")
//                } else {
//                    tts.speak("Now, Say the day you were born, For example, 19, 8, 6", TextToSpeech.QUEUE_FLUSH, null, "case_3")
//                    currentStep = 3
//                }
//            }
//            3 -> {
//                dayOfMonth = text
//                if (dayOfMonth.isBlank()) {
//                    tts.speak("We didn't get any input for your day of birth, Please repeat again  For example, 19, 8, 6", TextToSpeech.QUEUE_FLUSH, null, "case_3")
//                } else {
//                    tts.speak("Say the month you were born, For example, July, March", TextToSpeech.QUEUE_FLUSH, null, "case_4")
//                    currentStep = 4
//                }
//            }
//            //gt acc no, vibration and sound
//            4 -> {
//                monthOfBirth = text
//                if (monthOfBirth.isBlank()) {
//                    tts.speak("We didn't get any input for your month of birth, Please repeat again For example, July, March", TextToSpeech.QUEUE_FLUSH, null, "case_4")
//                } else {
//                    tts.speak("Say the year you were born, For example, 2005, 1995", TextToSpeech.QUEUE_FLUSH, null, "case_5")
//                    currentStep = 5
//                }
//            }
//            5 -> {
//                yearOfBirth = text
//                if (yearOfBirth.isBlank()) {
//                    tts.speak("We didn't get any input for your year of birth, Please repeat again For example, 2005, 1995", TextToSpeech.QUEUE_FLUSH, null, "case_5")
//                } else {
//                    tts.speak("Next step is to set up your PIN Code. Say a four-digit number that you'll use to log in to your account.", TextToSpeech.QUEUE_FLUSH, null, "case_6")
//                    currentStep = 6
//                }
//            }
//            6 -> {
//                pinCode = text.replace("\\s".toRegex(), "")
//                if (!(pinCode.length == 4 && pinCode.all { it.isDigit() })){
//                    tts.speak("Your PIN Code must be a four-digit number, Please repeat again", TextToSpeech.QUEUE_FLUSH, null, "case_6")
//                } else {
//                    spokenText = ""
//                    tts.speak("Now, Please Place your finger on the sensor to verify your identity.", TextToSpeech.QUEUE_FLUSH, null, "case_7")
//                    currentStep = 7
//                }
//            }
//        }
//    }
//
//    speechHelper.onListeningStateChanged = { state ->
//        isListening = state
//    }
//
//    val activity = context as? FragmentActivity // Safe cast
//    var authenticationResult by remember { mutableStateOf("Not Authenticated") }
//
//    tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
//        override fun onStart(utteranceId: String?) {
//        }
//
//        @SuppressLint("SuspiciousIndentation")
//        override fun onDone(utteranceId: String?) {
//            isSpeaking = false
//            Handler(Looper.getMainLooper()).post {
//                if (utteranceId == "case_7"){
//                    if (activity != null) {
//                      if (isBiometricAvailable(activity)) {
//                     showBiometricPrompt(
//                    activity = activity,
//                    onSuccess = {
//                        authenticationResult = "Authentication Succeeded!"
//                        tts.speak("Fingerprint Verification Successful", TextToSpeech.QUEUE_FLUSH, null, "case_8")
//                    },
//                    onFailure = {
//                        authenticationResult = "Authentication Failed!"
//                        tts.speak("Fingerprint Verification failed, Please try again!", TextToSpeech.QUEUE_FLUSH, null, "case_7")
//                    }
//                   )
//                 } else {
//                    promptEnrollBiometric(activity)
//                    authenticationResult = "Biometric not available or not configured."
//                     tts.speak("Biometric not set up on this device , Please try again!", TextToSpeech.QUEUE_FLUSH, null, "case_7")
//                  }
//                 }
//            } else if (utteranceId == "case_8"){
//                    navController.navigate("login/$firstName/$pinCode")
//                }
//             else{
//                    Handler(Looper.getMainLooper()).postDelayed({
//                        tts.stop()
//                        spokenText = ""
//                        speechHelper.startListening()
//                    }, 500)
//                }
//            }
//        }
//        override fun onError(utteranceId: String?) {
//            isSpeaking = false
//        }
//    })
//
//
//    //design
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .background(Color(0xFFFFFFFF))
//            .padding(20.dp),
//        verticalArrangement = Arrangement.SpaceAround
//    ) {
//        Row(
//            modifier = Modifier.fillMaxWidth(),
//            horizontalArrangement = Arrangement.End
//        ) {
//            Image(
//                painter = painterResource(id = R.drawable.gt_bank_logo),
//                contentDescription = "GT Bank Logo",
//                modifier = Modifier
//                    .size(80.dp)
//                    .padding(16.dp)
//            )
//        }
//        Column(
//            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.Center,
//            modifier = Modifier.weight(1f)
//        ) {
//            Spacer(modifier = Modifier.height(16.dp))
//            Text(
//                text = "Setting up your new Account",
//                fontSize = 32.sp,
//                fontWeight = FontWeight.SemiBold,
//                color = Color.Black,
//                textAlign = TextAlign.Center,
//                lineHeight = 35.sp
//            )
//
//            Spacer(modifier = Modifier.height(48.dp))
//
//            Card (
//                modifier = Modifier
//                    .fillMaxWidth(0.9f)
//                    .padding(start = 10.dp, end = 10.dp, top = 10.dp)
//                    .border(
//                        2.dp,
//                        color = Color(if (isSpeaking) 0xFFFF9950 else if (isListening) 0xFF52AE60 else 0xFFD9D9D9),
//                        shape = RoundedCornerShape(16.dp)
//                    ),
//                colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
//                shape = RoundedCornerShape(16.dp),
//            ) {
//                Column(
//                    modifier = Modifier.padding(16.dp),
//                    horizontalAlignment = Alignment.CenterHorizontally
//                ) {
//                    Text(
//                        text = spokenText,
//                        fontWeight = FontWeight.Normal,
//                        fontSize = 18.sp,
//                        textAlign = TextAlign.Center,
//                        modifier = Modifier.padding(16.dp)
//                    )
//                    Spacer(modifier = Modifier.height(16.dp))
//                }
//            }
//
//            Spacer(modifier = Modifier.height(16.dp))
//
//            Row(
//                modifier = Modifier.fillMaxWidth(0.8f),
//                verticalAlignment = Alignment.CenterVertically,
//                horizontalArrangement = Arrangement.End
//            ) {
//                Box(
//                    modifier = Modifier
//                        .size(10.dp)
//                        .background(
//                            color = Color(if (isSpeaking) 0xFFFF9950 else if (isListening) 0xFF52AE60 else 0xFFD9D9D9),
//                            shape = CircleShape
//                        )
//                )
//                Spacer(modifier = Modifier.width(5.dp))
//                Text(
//                    text = if (isSpeaking) "Speaking" else if (isListening) "Listening" else "Loading",
//                    color = Color(0xFF7B7B7B),
//                    fontSize = 12.sp,
//                )
//            }
//        }
//
//
//
//        RegisterRow()
//        Row(
//            modifier = Modifier.fillMaxWidth(),
//            verticalAlignment = Alignment.CenterVertically,
//            horizontalArrangement = Arrangement.Center
//        ) {
//            HorizontalDivider(
//                modifier = Modifier
//                    .fillMaxWidth(0.8f)
//                    .padding(top = 7.dp),
//                thickness = 1.dp,
//                color = Color(0xFFD9D9D9)
//            )
//        }
//    }
//}
//
//@Composable
//fun RegisterRow() {
//    Row(
//        modifier = Modifier.fillMaxWidth(),
//        verticalAlignment = Alignment.CenterVertically,
//        horizontalArrangement = Arrangement.Center
//    ) {
//        Text(
//            text = "Account Set Up Screen",
//            color = Color(0xFF7B7B7B),
//            fontSize = 14.sp
//        )
//
//    }
//}


package com.example.voice_payment_app
import android.annotation.SuppressLint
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
fun RegisterScreen(navController: NavController, tts: TextToSpeech,  isTTSReady: Boolean) {
    //logic

    var isSpeaking by remember { mutableStateOf(false) }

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

            tts.speak("Firstly, What name should we call you", TextToSpeech.QUEUE_FLUSH, null, "case_1")
        }
    }

    val context = LocalContext.current

    val speechHelper = remember { SpeechHelper(context) }
    var spokenText by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var currentStep by remember { mutableIntStateOf(1) }

    var firstName by remember { mutableStateOf("") }
    var accountNo by remember { mutableStateOf("") }
    var pinCode by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }


    speechHelper.onResult = { text ->
        spokenText = text

        when (currentStep) {
            1 -> {
                firstName = text
                if (firstName.isBlank()){
                    tts.speak("We didn't get any input for your name, Please repeat your name again", TextToSpeech.QUEUE_FLUSH, null, "case_1")
                } else {
                    tts.speak("Okay $firstName Now, Say your 10 digit account number", TextToSpeech.QUEUE_FLUSH, null, "case_2")
                    currentStep = 2
                    isSpeaking = true
                }
            }
            2 -> {
                accountNo = text.replace("\\s".toRegex(), "")
                if (!(accountNo.length == 10 && accountNo.all { it.isDigit() })){
                    tts.speak("Your Account Number must be ten digits, Please repeat again", TextToSpeech.QUEUE_FLUSH, null, "case_2")
                } else {
                    spokenText = ""
                    tts.speak("Now, Please say your date of birth in this format 12th of July 2005", TextToSpeech.QUEUE_FLUSH, null, "case_3")
                    currentStep = 3
                    isSpeaking = true
                }
            }
            3 -> {
                dob = text
                if (dob.isBlank()) {
                    tts.speak("We didn't get any input for your date of birth, Please repeat again in this format day, month and year", TextToSpeech.QUEUE_FLUSH, null, "case_3")
                    isSpeaking = true
                } else {
                    tts.speak("Next step is to set up your PIN Code. Say a four-digit number that you'll use to log in to your account.", TextToSpeech.QUEUE_FLUSH, null, "case_4")
                    currentStep = 4
                    isSpeaking = true
                }
            }
            4 -> {
                pinCode = text.replace("\\s".toRegex(), "")
                if (!(pinCode.length == 4 && pinCode.all { it.isDigit() })){
                    tts.speak("Your PIN Code must be a four-digit number, Please repeat again", TextToSpeech.QUEUE_FLUSH, null, "case_4")
                    isSpeaking = true
                } else {
                    spokenText = ""
                    tts.speak("Now, Please Place your finger on the sensor to verify your identity.", TextToSpeech.QUEUE_FLUSH, null, "case_5")
                    currentStep = 5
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

        @SuppressLint("SuspiciousIndentation")
        override fun onDone(utteranceId: String?) {
            isSpeaking = false
            Handler(Looper.getMainLooper()).post {
                if (utteranceId == "case_1" || utteranceId == "case_2" || utteranceId == "case_3" || utteranceId == "case_4") {
                    Handler(Looper.getMainLooper()).postDelayed({
                        tts.stop()
                        spokenText = ""
                        speechHelper.startListening()
                    }, 500)
                }
                else if (utteranceId == "case_5"){
                    if (activity != null) {
                        if (isBiometricAvailable(activity)) {
                            showBiometricPrompt(
                                activity = activity,
                                onSuccess = {
                                    authenticationResult = "Authentication Succeeded!"
                                    tts.speak("Fingerprint Verification Successful", TextToSpeech.QUEUE_FLUSH, null, "case_6")
                                },
                                onFailure = {
                                    authenticationResult = "Authentication Failed!"
                                    tts.speak("Fingerprint Verification failed, Please try again!", TextToSpeech.QUEUE_FLUSH, null, "case_5")
                                }
                            )
                        } else {
                            promptEnrollBiometric(activity)
                            authenticationResult = "Biometric not available or not configured."
                            tts.speak("Biometric not set up on this device , Please try again!", TextToSpeech.QUEUE_FLUSH, null, "case_5")
                        }
                    }
                }
                else if (utteranceId == "case_6"){
                    navController.navigate("login/$firstName/$pinCode")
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
                text = "Setting up your new Account",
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



        RegisterRow()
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
fun RegisterRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Account Set Up Screen",
            color = Color(0xFF7B7B7B),
            fontSize = 14.sp
        )

    }
}


