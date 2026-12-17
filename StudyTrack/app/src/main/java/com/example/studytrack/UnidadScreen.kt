    package com.example.studytrack

    import androidx.compose.foundation.layout.Arrangement
    import androidx.compose.foundation.layout.Column
    import androidx.compose.foundation.layout.Row
    import androidx.compose.foundation.layout.Spacer
    import androidx.compose.foundation.layout.fillMaxWidth
    import androidx.compose.foundation.layout.height
    import androidx.compose.foundation.layout.padding
    import androidx.compose.foundation.layout.width
    import androidx.compose.foundation.rememberScrollState
    import androidx.compose.foundation.shape.CircleShape
    import androidx.compose.foundation.shape.RoundedCornerShape
    import androidx.compose.foundation.verticalScroll
    import androidx.compose.material.icons.Icons
    import androidx.compose.material.icons.filled.MenuBook
    import androidx.compose.material3.Card
    import androidx.compose.material3.CardDefaults
    import androidx.compose.material3.LinearProgressIndicator
    import androidx.compose.material3.Text
    import androidx.compose.runtime.Composable
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.draw.clip
    import androidx.compose.ui.graphics.Color
    import androidx.compose.ui.text.font.FontWeight
    import androidx.compose.ui.unit.dp
    import androidx.compose.ui.unit.sp

    @Composable
    fun UnidadScreen(
        indiceAsignatura: Int,
        indiceUnidad: Int,
        onVolver: () -> Unit,
        onClickMaterial: (Int) -> Unit
    ) {
        val unidad = asignaturas[indiceAsignatura].unidades[indiceUnidad]

        Column {
            BarraSuperior(unidad.nombre, onVolver)

            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconoCuadrado(Azul, Icons.Default.MenuBook, 48.dp)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(unidad.nombre, fontWeight = FontWeight.SemiBold)
                                Text(unidad.tema, fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Tu progreso en la unidad", fontSize = 12.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LinearProgressIndicator(
                                progress = { unidad.progreso },
                                color = Verde,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(CircleShape)
                            )
                            Text("  ${(unidad.progreso * 100).toInt()}%", fontSize = 12.sp, color = Verde)
                        }
                    }
                }

                Text("Materiales de la unidad", fontWeight = FontWeight.Bold)

                if (unidad.materiales.isEmpty()) {
                    Text("Aún no hay materiales en esta unidad.", fontSize = 12.sp, color = Color.Gray)
                }

                unidad.materiales.forEachIndexed { indice, material ->
                    MaterialItem(material, onClick = { onClickMaterial(indice) })
                }
            }
        }
    }