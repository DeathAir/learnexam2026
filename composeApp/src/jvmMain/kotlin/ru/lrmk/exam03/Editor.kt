package ru.lrmk.exam03

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import ru.lrmk.exam03.database.User
import sun.security.jgss.GSSUtil.login
import java.time.LocalDate

@Composable
fun Editor(client: Client) {
    val users by produceState(mutableListOf()) {
        value = client.users().toMutableList()
    }

    Column (modifier = Modifier
        .fillMaxSize()
        .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center)
    {
        Text("Вы успешно авторизовались", fontSize = 20.sp)
        Spacer(Modifier.height(5.dp))
        Text("Редактор пользователей", fontSize = 16.sp)

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.primary)
                Row(modifier = Modifier
                    .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    )
                {
                    VerticalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.height(32.dp))

                    Text(
                        text = "Логин",
                        modifier = Modifier.weight(2f),
                        fontWeight = FontWeight.Bold,
                    )
                    VerticalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.height(32.dp))
                    Text(
                        text = "Пароль",
                        modifier = Modifier.weight(2f),
                        fontWeight = FontWeight.Bold,
                    )
                    VerticalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.height(32.dp))
                    Icon(Icons.Default.Settings, contentDescription = "", Modifier.size(30.dp))
                    VerticalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.height(32.dp))
                    Icon(Icons.Default.Edit, contentDescription = "", Modifier.size(30.dp))
                    VerticalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.height(32.dp))
                    Icon(Icons.Default.Delete, contentDescription = "", Modifier.size(30.dp))
                    VerticalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.height(32.dp))

                }
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.primary)


            }
            items(users) {user ->
                var login by remember(user) { mutableStateOf(user.login) }
                var password by remember(user) { mutableStateOf(user.password) }
                var admin by remember(user) { mutableStateOf(user.admin == 1L) }
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.primary)
                Row(modifier = Modifier
                    .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                )
                {
                    VerticalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.height(32.dp))

                    BasicTextField(login,{login = it}, modifier = Modifier.weight(2f), textStyle = LocalTextStyle.current)
                    VerticalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.height(32.dp))

                    BasicTextField(password,{password = it}, modifier = Modifier.weight(2f), textStyle = LocalTextStyle.current)
                    VerticalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.height(32.dp))

                    Checkbox(checked = admin, onCheckedChange = {admin = it}, modifier = Modifier.size(30.dp))
                    VerticalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.height(32.dp))

                    IconButton(onClick = {}, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Check, contentDescription = "", tint = MaterialTheme.colorScheme.primary)
                    }
                    VerticalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.height(32.dp))
                    IconButton(onClick = {}, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Clear, contentDescription = "", tint = MaterialTheme.colorScheme.error)
                    }
                    VerticalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.height(32.dp))

                }

                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.primary)
            }

            item(){
                var txt by remember {mutableStateOf("")}
                OutlinedTextField(value = txt,
                    onValueChange = {txt = it},
                    label = {Text("Новый пользователь")},
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = {}) {
                            Icon(Icons.Default.Add, contentDescription = "", tint = MaterialTheme.colorScheme.primary)

                        }
                    }
                    )

            }

        }


    }
}