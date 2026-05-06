package ru.lrmk.exam03

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.ktor.client.call.*
import io.ktor.client.request.patch
import kotlinx.coroutines.launch
import ru.lrmk.exam03.database.User



@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppScreen(){
    var isLoggedIn by remember { mutableStateOf(false) }
    val client = remember { Client() }
    var user: User? by remember { mutableStateOf(null) }
    var showEditor by remember { mutableStateOf(false) }

//    if (isLoggedIn) user?.let {
//        Changepassword(
//            it, client,
//            onLogout = { isLoggedIn = false },
//        )
//    }
//    else {
//        Application(
//            onLoginSuccess = {
//                user = it
//                isLoggedIn = true
//            }
//        )
//    }

    when {
        showEditor -> {
            Editor(client)
        }
        isLoggedIn && user != null -> {
            Changepassword(
                user = user!!,
                client = client,
                onLogout = { updatedUser ->
                    user = updatedUser
                    isLoggedIn = false
                },
                onAdminSuccess = {
                    showEditor = true
                }
            )
        }
        else -> {
            Application(
                onLoginSuccess = { loggedInUser ->
                    user = loggedInUser
                    isLoggedIn = true
                }
            )
        }
    }


}

@Composable
fun Application(onLoginSuccess: (User) -> Unit) {
    val client = remember { Client() }
    val scope = rememberCoroutineScope()
    var login by remember { mutableStateOf("")}
    var password by remember { mutableStateOf("")}
    var error by remember { mutableStateOf("") }



    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    )
    {
        OutlinedTextField(
            value = login,
            onValueChange = { login = it },
            label = { Text("Login") },
            leadingIcon = {
                Icon(Icons.Default.Email, contentDescription = null)
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Пароль") },
            leadingIcon = {
                Icon(Icons.Default.Lock, contentDescription = null)
            },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        if (error.isNotBlank()) {
            Text(error, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(10.dp))

        Button(onClick = {
            if (login.isEmpty() || password.isEmpty()) error = "Пожалуйста, укажите логин и пароль"
            else scope.launch {
                error = ""
                val login = client.login(login, password)
                when (login.status.value) {
                    200 -> {
                        onLoginSuccess(login.body())
                    }
                    401 -> error = "Вы заблокированы. Обратитесь к администратору"
                    403 -> error = "Вы ввели неверный логин или пароль. Пожалуйста, проверьте ещё раз введенные данные"
                    else -> error = login.status.toString()
                }
            }

        }) {
            Text("Войти", fontSize = 16.sp)
        }
    }

}

@Composable
fun Changepassword(
    user: User,
    client: Client,
    onLogout: (User) -> Unit,
    onAdminSuccess: () -> Unit

) {
    val scope = rememberCoroutineScope()
    var password by remember { mutableStateOf("")}
    var new_password by remember { mutableStateOf("")}
    var password_repeat by remember { mutableStateOf("")}
    var error by remember { mutableStateOf("") }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ){
        Text("Вы успешно авторизовались", fontSize = 20.sp)
        Text("Пожалуйста поменяйте пароль", fontSize = 20.sp)

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Старый пароль") },
            leadingIcon = {
                Icon(Icons.Default.Lock, contentDescription = null)
            },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = new_password,
            onValueChange = { new_password = it },
            label = { Text("Новый пароль") },
            leadingIcon = {
                Icon(Icons.Default.Lock, contentDescription = null)
            },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = password_repeat,
            onValueChange = { password_repeat = it },
            label = { Text("Новый пароль (ещё раз)") },
            leadingIcon = {
                Icon(Icons.Default.Lock, contentDescription = null)
            },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        if (error.isNotBlank()) {
            Text(error, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(10.dp))

        Button(onClick = {
            if (password.isEmpty()) error = "Пожалуйста, заполните данное поле"
            if (new_password.isEmpty()) error = "Пожалуйста, заполните данное поле"
            if (password_repeat.isEmpty()) error = "Пожалуйста, заполните данное поле"
            if (user.password.startsWith(user.login))
            if (password!=user.password) error = "Неправильный пароль"
            if (password_repeat!=new_password) error = "Пароли не совпадают"
            else scope.launch {
                error = ""
                val new = user.copy(password = new_password)
                val updated = client.update(user = new)
                when (updated.status.value) {
                    200 -> {
                        if (user.admin == 1L) {
                            onAdminSuccess()
                        } else {
                            onLogout(new)
                        }
                    }
                    401 -> error = "Вы заблокированы. Обратитесь к администратору"
                    403 -> error = "Вы ввели неверный логин или пароль. Пожалуйста, проверьте ещё раз введенные данные"
                    else -> error = updated.status.toString()
                }
            }
        }) {
            Text("Сменить пароль", fontSize = 16.sp)
        }
    }




}