package com.example.solevaulttv

// ============================================================================
//  SoleVault — Catálogo interactivo de tenis para Android TV
//  Lenguaje: Kotlin | UI: Jetpack Compose + TV Material 3
//  Todo el proyecto vive en este único archivo para compilar rápido.
// ============================================================================

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import androidx.tv.material3.darkColorScheme
import java.util.Locale

// ============================================================================
// 1. MODELOS DE DATOS
// ============================================================================

enum class Categoria(val etiqueta: String) {
    RUNNING("Running"),
    URBANO("Urbano"),
    BASQUETBOL("Básquetbol")
}

enum class Disponibilidad(val etiqueta: String, val color: Color) {
    DISPONIBLE("Disponible en tienda", Color(0xFF4CAF50)),
    POCAS_UNIDADES("¡Últimas unidades!", Color(0xFFFFB300)),
    AGOTADO("Agotado temporalmente", Color(0xFFE53935))
}

data class Tenis(
    val id: Int,
    val nombre: String,
    val categoria: Categoria,
    val precio: Double,
    val tallas: List<String>,
    val descripcion: String,
    val disponibilidad: Disponibilidad,
    val nombreDrawable: String,
    val colorAcento: Color
)

data class ItemCarrito(
    val tenis: Tenis,
    val talla: String
)

// ============================================================================
// 2. CATÁLOGO DE 10 MODELOS
// ============================================================================

val catalogoTenis: List<Tenis> = listOf(
    Tenis(
        id = 1,
        nombre = "AirStride Runner",
        categoria = Categoria.RUNNING,
        precio = 2399.0,
        tallas = listOf("25", "26", "27", "28", "29"),
        descripcion = "Zapatilla ligera de running con malla transpirable y amortiguación de aire para entrenamientos diarios en asfalto.",
        disponibilidad = Disponibilidad.DISPONIBLE,
        nombreDrawable = "tenis_airstride_runner",
        colorAcento = Color(0xFF1E88E5)
    ),
    Tenis(
        id = 2,
        nombre = "MetroCourt Low",
        categoria = Categoria.URBANO,
        precio = 1799.0,
        tallas = listOf("24", "25", "26", "27", "28"),
        descripcion = "Diseño bajo y minimalista inspirado en las canchas de la ciudad. Cómodo para todo el día y fácil de combinar.",
        disponibilidad = Disponibilidad.DISPONIBLE,
        nombreDrawable = "tenis_metrocourt_low",
        colorAcento = Color(0xFF8E24AA)
    ),
    Tenis(
        id = 3,
        nombre = "HoopsPro Mid",
        categoria = Categoria.BASQUETBOL,
        precio = 2899.0,
        tallas = listOf("26", "27", "28", "29", "30"),
        descripcion = "Bota media con soporte de tobillo reforzado y suela de tracción multidireccional para cambios rápidos en cancha.",
        disponibilidad = Disponibilidad.POCAS_UNIDADES,
        nombreDrawable = "tenis_hoopspro_mid",
        colorAcento = Color(0xFFFB8C00)
    ),
    Tenis(
        id = 4,
        nombre = "CloudDash 90",
        categoria = Categoria.RUNNING,
        precio = 2699.0,
        tallas = listOf("25", "26", "27", "28"),
        descripcion = "Mediasuela de espuma ultra suave que ofrece sensación de flotar en carreras largas y recuperación activa.",
        disponibilidad = Disponibilidad.DISPONIBLE,
        nombreDrawable = "tenis_clouddash_90",
        colorAcento = Color(0xFF00ACC1)
    ),
    Tenis(
        id = 5,
        nombre = "StreetGrip Classic",
        categoria = Categoria.URBANO,
        precio = 1599.0,
        tallas = listOf("24", "25", "26", "27", "28", "29"),
        descripcion = "El clásico de calle con suela de goma vulcanizada, gran agarre y un estilo atemporal que nunca pasa de moda.",
        disponibilidad = Disponibilidad.DISPONIBLE,
        nombreDrawable = "tenis_streetgrip_classic",
        colorAcento = Color(0xFF6D4C41)
    ),
    Tenis(
        id = 6,
        nombre = "AeroPulse Max",
        categoria = Categoria.BASQUETBOL,
        precio = 3199.0,
        tallas = listOf("27", "28", "29", "30"),
        descripcion = "Máxima amortiguación para saltos y aterrizajes explosivos. Cápsula de aire visible en el talón y ajuste tipo calcetín.",
        disponibilidad = Disponibilidad.DISPONIBLE,
        nombreDrawable = "tenis_aeropulse_max",
        colorAcento = Color(0xFFE53935)
    ),
    Tenis(
        id = 7,
        nombre = "RetroJump 88",
        categoria = Categoria.BASQUETBOL,
        precio = 2499.0,
        tallas = listOf("25", "26", "27", "28"),
        descripcion = "Edición retro de los años 80 con paneles de cuero y colores vibrantes. Rendimiento clásico con look de colección.",
        disponibilidad = Disponibilidad.POCAS_UNIDADES,
        nombreDrawable = "tenis_retrojump_88",
        colorAcento = Color(0xFFD81B60)
    ),
    Tenis(
        id = 8,
        nombre = "TrailBlaze GTX",
        categoria = Categoria.RUNNING,
        precio = 3499.0,
        tallas = listOf("26", "27", "28", "29"),
        descripcion = "Pensado para senderos y clima húmedo: membrana impermeable, suela con tacos profundos y protección en la punta.",
        disponibilidad = Disponibilidad.DISPONIBLE,
        nombreDrawable = "tenis_trailblaze_gtx",
        colorAcento = Color(0xFF43A047)
    ),
    Tenis(
        id = 9,
        nombre = "VelvetStep Suede",
        categoria = Categoria.URBANO,
        precio = 1999.0,
        tallas = listOf("23", "24", "25", "26", "27"),
        descripcion = "Gamuza suave con acabado aterciopelado y plantilla acolchada. Elegancia casual para el día a día.",
        disponibilidad = Disponibilidad.AGOTADO,
        nombreDrawable = "tenis_velvetstep_suede",
        colorAcento = Color(0xFF5E35B1)
    ),
    Tenis(
        id = 10,
        nombre = "TurboTrack Elite",
        categoria = Categoria.RUNNING,
        precio = 3899.0,
        tallas = listOf("26", "27", "28", "29", "30"),
        descripcion = "Modelo de competencia con placa de fibra de carbono y peso pluma, diseñado para romper tus marcas personales.",
        disponibilidad = Disponibilidad.POCAS_UNIDADES,
        nombreDrawable = "tenis_turbotrack_elite",
        colorAcento = Color(0xFFFFD600)
    )
)

// ============================================================================
// 3. ILUSTRACIÓN VECTORIAL POR CÓDIGO + RESPALDO DRAWABLE
// ============================================================================

@Composable
fun obtenerDrawableSiExiste(nombre: String): Int {
    val contexto = LocalContext.current
    return remember(nombre) {
        contexto.resources.getIdentifier(nombre, "drawable", contexto.packageName)
    }
}

/**
 * Dibuja un tenis estilizado mediante código Compose según la categoría del modelo,
 * para tener visuales limpios y sin depender de archivos externos.
 */
@Composable
fun IlustracionTenisCodigo(
    categoria: Categoria,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val baseY = h * 0.72f
        val suelaAlto = h * 0.11f

        // Sombra suave debajo del tenis
        drawOval(
            color = Color.Black.copy(alpha = 0.35f),
            topLeft = Offset(w * 0.12f, baseY + suelaAlto + h * 0.02f),
            size = Size(w * 0.76f, h * 0.06f)
        )

        // Suela principal redondeada
        drawRoundRect(
            color = Color.White.copy(alpha = 0.92f),
            topLeft = Offset(w * 0.14f, baseY),
            size = Size(w * 0.72f, suelaAlto),
            cornerRadius = CornerRadius(suelaAlto * 0.5f, suelaAlto * 0.5f)
        )

        // Detalle de suela según categoría
        when (categoria) {
            Categoria.RUNNING -> {
                // Franja dinámica en la mediasuela
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.22f),
                    topLeft = Offset(w * 0.22f, baseY + suelaAlto * 0.35f),
                    size = Size(w * 0.54f, suelaAlto * 0.32f),
                    cornerRadius = CornerRadius(suelaAlto * 0.2f, suelaAlto * 0.2f)
                )
            }
            Categoria.URBANO -> {
                // Línea clásica de suela vulcanizada
                drawLine(
                    color = Color.Black.copy(alpha = 0.28f),
                    start = Offset(w * 0.16f, baseY + suelaAlto * 0.55f),
                    end = Offset(w * 0.84f, baseY + suelaAlto * 0.55f),
                    strokeWidth = h * 0.015f,
                    cap = StrokeCap.Round
                )
            }
            Categoria.BASQUETBOL -> {
                // Cápsula/refuerzo en el talón
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.28f),
                    topLeft = Offset(w * 0.17f, baseY + suelaAlto * 0.18f),
                    size = Size(w * 0.22f, suelaAlto * 0.64f),
                    cornerRadius = CornerRadius(suelaAlto * 0.3f, suelaAlto * 0.3f)
                )
            }
        }

        // Silueta del cuerpo superior del tenis
        val alturaCuello = when (categoria) {
            Categoria.RUNNING -> h * 0.38f
            Categoria.URBANO -> h * 0.42f
            Categoria.BASQUETBOL -> h * 0.28f
        }

        val silueta = Path().apply {
            moveTo(w * 0.17f, baseY)
            lineTo(w * 0.22f, alturaCuello)
            quadraticTo(w * 0.31f, alturaCuello - h * 0.03f, w * 0.39f, alturaCuello + h * 0.03f)
            lineTo(w * 0.44f, h * 0.53f)
            quadraticTo(w * 0.66f, h * 0.56f, w * 0.84f, h * 0.63f)
            quadraticTo(w * 0.88f, h * 0.66f, w * 0.84f, baseY)
            close()
        }

        drawPath(
            path = silueta,
            brush = Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.95f),
                    Color.White.copy(alpha = 0.72f)
                )
            )
        )

        drawPath(
            path = silueta,
            color = Color.White.copy(alpha = 0.45f),
            style = Stroke(width = h * 0.012f, join = StrokeJoin.Round)
        )

        // Agujetas estilizadas
        val colorAgujeta = Color(0xFF141822)
        val grosorAgujeta = h * 0.018f
        for (i in 0..2) {
            val yAgujeta = h * (0.45f + i * 0.045f)
            drawLine(
                color = colorAgujeta,
                start = Offset(w * (0.40f + i * 0.02f), yAgujeta),
                end = Offset(w * (0.52f + i * 0.02f), yAgujeta + h * 0.015f),
                strokeWidth = grosorAgujeta,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun ImagenTenis(tenis: Tenis, modifier: Modifier = Modifier) {
    val drawableId = obtenerDrawableSiExiste(tenis.nombreDrawable)

    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                listOf(
                    tenis.colorAcento,
                    tenis.colorAcento.copy(alpha = 0.45f),
                    Color(0xFF1A1A1F)
                )
            )
        ),
        contentAlignment = Alignment.Center
    ) {
        if (drawableId != 0) {
            Image(
                painter = painterResource(id = drawableId),
                contentDescription = "Imagen del tenis ${tenis.nombre}",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            )
        } else {
            IlustracionTenisCodigo(
                categoria = tenis.categoria,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            )
        }
    }
}

// ============================================================================
// 4. ACTIVIDAD PRINCIPAL Y NAVEGACIÓN POR ESTADOS
// ============================================================================

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalTvMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF00E5FF),
                    onPrimary = Color.Black,
                    background = Color(0xFF0F0F14),
                    onBackground = Color.White,
                    surface = Color(0xFF1A1A22),
                    onSurface = Color.White
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RectangleShape
                ) {
                    SoleVaultApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun SoleVaultApp() {
    var enBienvenida by rememberSaveable { mutableStateOf(true) }
    var idSeleccionado by rememberSaveable { mutableStateOf<Int?>(null) }
    var mostrarCarrito by rememberSaveable { mutableStateOf(false) }
    val carrito = remember { mutableStateListOf<ItemCarrito>() }

    val tenisSeleccionado = catalogoTenis.find { it.id == idSeleccionado }

    BackHandler(enabled = !enBienvenida && (tenisSeleccionado != null || mostrarCarrito)) {
        if (mostrarCarrito) {
            mostrarCarrito = false
        } else {
            idSeleccionado = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when {
            enBienvenida -> {
                PantallaBienvenida(onEntrar = { enBienvenida = false })
            }
            mostrarCarrito -> {
                PantallaCarrito(
                    items = carrito,
                    onEliminar = { indice ->
                        if (indice in carrito.indices) {
                            carrito.removeAt(indice)
                        }
                    },
                    onVaciar = { carrito.clear() },
                    onRegresar = { mostrarCarrito = false }
                )
            }
            tenisSeleccionado != null -> {
                PantallaDetalle(
                    tenis = tenisSeleccionado,
                    onAgregarAlCarrito = { talla ->
                        carrito.add(ItemCarrito(tenis = tenisSeleccionado, talla = talla))
                    },
                    onAbrirCarrito = { mostrarCarrito = true },
                    onIrInicio = {
                        idSeleccionado = null
                        mostrarCarrito = false
                        enBienvenida = true
                    },
                    cantidadEnCarrito = carrito.size,
                    onRegresar = { idSeleccionado = null }
                )
            }
            else -> {
                PantallaCatalogo(
                    cantidadEnCarrito = carrito.size,
                    onAbrirCarrito = { mostrarCarrito = true },
                    onIrInicio = { enBienvenida = true },
                    onSeleccionar = { idSeleccionado = it.id }
                )
            }
        }
    }
}

// ============================================================================
// 5. PANTALLA DE BIENVENIDA / INICIO
// ============================================================================

@Composable
fun PantallaBienvenida(onEntrar: () -> Unit) {
    val focoBotonComenzar = remember { FocusRequester() }
    var botonEnFoco by remember { mutableStateOf(false) }
    val escalaBoton by animateFloatAsState(
        if (botonEnFoco) 1.07f else 1f,
        label = "escalaBotonComenzar"
    )
    val fondoId = obtenerDrawableSiExiste("fondo_bienvenida_solevault")

    LaunchedEffect(Unit) {
        focoBotonComenzar.requestFocus()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF142838),
                        Color(0xFF0E1118),
                        Color(0xFF08090C)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (fondoId != 0) {
            Image(
                painter = painterResource(id = fondoId),
                contentDescription = "Fondo de colección SoleVault",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF08090C).copy(alpha = 0.65f),
                                Color(0xFF08090C).copy(alpha = 0.25f),
                                Color(0xFF08090C).copy(alpha = 0.35f)
                            )
                        )
                    )
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier
                .padding(48.dp)
                .fillMaxWidth(0.68f)
                .clip(RoundedCornerShape(32.dp))
                .background(Color(0xFF141822).copy(alpha = 0.90f))
                .border(
                    width = 1.5.dp,
                    color = Color(0xFF00E5FF).copy(alpha = 0.55f),
                    shape = RoundedCornerShape(32.dp)
                )
                .padding(horizontal = 44.dp, vertical = 40.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.Black)
                    .border(2.5.dp, Color(0xFF00E5FF), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SV",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }

            Text(
                text = "SoleVault",
                fontSize = 54.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Cada paso cuenta. Encuentra tu par.",
                fontSize = 22.sp,
                color = Color(0xFFB8BCC8),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .scale(escalaBoton)
                    .focusRequester(focoBotonComenzar)
                    .clip(RoundedCornerShape(50))
                    .onFocusChanged { botonEnFoco = it.isFocused }
                    .clickable(onClick = onEntrar)
                    .background(
                        if (botonEnFoco) {
                            Brush.horizontalGradient(listOf(Color.White, Color(0xFFE0FAFF)))
                        } else {
                            Brush.horizontalGradient(listOf(Color(0xFF00E5FF), Color(0xFF00B8D4)))
                        }
                    )
                    .border(
                        width = if (botonEnFoco) 3.dp else 0.dp,
                        color = Color.White,
                        shape = RoundedCornerShape(50)
                    )
                    .padding(horizontal = 44.dp, vertical = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Comenzar",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black
                )
            }
        }
    }
}

// ============================================================================
// 6. ENCABEZADO CON LOGO + NOMBRE + INICIO + CARRITO
// ============================================================================

@Composable
fun EncabezadoSoleVault(
    cantidadEnCarrito: Int,
    onAbrirCarrito: () -> Unit,
    onIrInicio: () -> Unit,
    compacto: Boolean = false,
    mostrarBotonInicio: Boolean = true
) {
    var inicioEnFoco by remember { mutableStateOf(false) }
    val escalaInicio by animateFloatAsState(
        if (inicioEnFoco) 1.08f else 1f,
        label = "escalaInicio"
    )

    var carritoEnFoco by remember { mutableStateOf(false) }
    val escalaCarrito by animateFloatAsState(
        if (carritoEnFoco) 1.08f else 1f,
        label = "escalaCarrito"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (compacto) 48.dp else 58.dp)
                    .clip(RoundedCornerShape(if (compacto) 13.dp else 16.dp))
                    .background(Color.Black)
                    .border(2.dp, Color(0xFF00E5FF), RoundedCornerShape(if (compacto) 13.dp else 16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SV",
                    fontSize = if (compacto) 20.sp else 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }

            Column {
                Text(
                    text = "SoleVault",
                    fontSize = if (compacto) 32.sp else 40.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                if (!compacto) {
                    Text(
                        text = "Usa las flechas y Enter para explorar y comprar",
                        fontSize = 18.sp,
                        color = Color(0xFFB0B0BC)
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (mostrarBotonInicio) {
                Box(
                    modifier = Modifier
                        .scale(escalaInicio)
                        .clip(RoundedCornerShape(50))
                        .onFocusChanged { inicioEnFoco = it.isFocused }
                        .clickable(onClick = onIrInicio)
                        .background(
                            if (inicioEnFoco) Color.White else Color(0xFF23232E)
                        )
                        .border(
                            width = if (inicioEnFoco) 3.dp else 1.5.dp,
                            color = if (inicioEnFoco) Color(0xFF00E5FF) else Color(0xFF4A4A5C),
                            shape = RoundedCornerShape(50)
                        )
                        .padding(
                            horizontal = if (compacto) 18.dp else 22.dp,
                            vertical = if (compacto) 10.dp else 14.dp
                        )
                ) {
                    Text(
                        text = "Inicio",
                        fontSize = if (compacto) 18.sp else 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (inicioEnFoco) Color.Black else Color.White
                    )
                }
            }

            Box(
                modifier = Modifier
                    .scale(escalaCarrito)
                    .clip(RoundedCornerShape(50))
                    .onFocusChanged { carritoEnFoco = it.isFocused }
                    .clickable(onClick = onAbrirCarrito)
                    .background(
                        if (carritoEnFoco) Color(0xFF00E5FF) else Color(0xFF23232E)
                    )
                    .border(
                        width = if (carritoEnFoco) 3.dp else 1.5.dp,
                        color = Color(0xFF00E5FF),
                        shape = RoundedCornerShape(50)
                    )
                    .padding(
                        horizontal = if (compacto) 20.dp else 24.dp,
                        vertical = if (compacto) 10.dp else 14.dp
                    )
            ) {
                Text(
                    text = "Carrito ($cantidadEnCarrito)",
                    fontSize = if (compacto) 18.sp else 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (carritoEnFoco) Color.Black else Color.White
                )
            }
        }
    }
}

// ============================================================================
// 7. PANTALLA PRINCIPAL (ESCAPARATE)
// ============================================================================

@Composable
fun PantallaCatalogo(
    cantidadEnCarrito: Int,
    onAbrirCarrito: () -> Unit,
    onIrInicio: () -> Unit,
    onSeleccionar: (Tenis) -> Unit
) {
    var filtroActivo by rememberSaveable { mutableStateOf<Categoria?>(null) }

    val tenisVisibles = if (filtroActivo == null) {
        catalogoTenis
    } else {
        catalogoTenis.filter { it.categoria == filtroActivo }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 48.dp, vertical = 28.dp)
    ) {
        EncabezadoSoleVault(
            cantidadEnCarrito = cantidadEnCarrito,
            onAbrirCarrito = onAbrirCarrito,
            onIrInicio = onIrInicio
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ChipFiltro("Todos", filtroActivo == null) { filtroActivo = null }
            Categoria.entries.forEach { categoria ->
                ChipFiltro(categoria.etiqueta, filtroActivo == categoria) {
                    filtroActivo = categoria
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(tenisVisibles, key = { it.id }) { tenis ->
                TarjetaTenis(tenis = tenis, onClick = { onSeleccionar(tenis) })
            }
        }
    }
}

@Composable
fun ChipFiltro(texto: String, seleccionado: Boolean, onClick: () -> Unit) {
    var enFoco by remember { mutableStateOf(false) }
    val escala by animateFloatAsState(if (enFoco) 1.1f else 1f, label = "escalaChip")

    Box(
        modifier = Modifier
            .scale(escala)
            .clip(RoundedCornerShape(50))
            .onFocusChanged { enFoco = it.isFocused }
            .clickable(onClick = onClick)
            .background(
                if (seleccionado) Color(0xFF00E5FF) else Color(0xFF2A2A35)
            )
            .border(
                width = if (enFoco) 4.dp else 0.dp,
                color = Color.White,
                shape = RoundedCornerShape(50)
            )
            .padding(horizontal = 32.dp, vertical = 12.dp)
    ) {
        Text(
            text = texto,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (seleccionado) Color.Black else Color.White
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun TarjetaTenis(tenis: Tenis, onClick: () -> Unit) {
    var enFoco by remember { mutableStateOf(false) }
    val escala by animateFloatAsState(if (enFoco) 1.07f else 1f, label = "escalaTarjeta")

    Card(
        onClick = onClick,
        shape = CardDefaults.shape(shape = RoundedCornerShape(20.dp)),
        colors = CardDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surface,
            focusedContainerColor = MaterialTheme.colorScheme.surface
        ),
        border = CardDefaults.border(
            focusedBorder = androidx.tv.material3.Border(
                border = BorderStroke(4.dp, Color(0xFF00E5FF)),
                shape = RoundedCornerShape(20.dp)
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .scale(escala)
            .onFocusChanged { enFoco = it.isFocused }
    ) {
        Column {
            ImagenTenis(
                tenis = tenis,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.4f)
            )

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = tenis.nombre,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1
                )
                Text(
                    text = tenis.categoria.etiqueta,
                    fontSize = 17.sp,
                    color = Color(0xFFB0B0BC)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = formatearPrecio(tenis.precio),
                    fontSize = 25.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF00E5FF)
                )
                Text(
                    text = "Tallas: ${tenis.tallas.first()} – ${tenis.tallas.last()} MX",
                    fontSize = 16.sp,
                    color = Color(0xFFB0B0BC)
                )
            }
        }
    }
}

// ============================================================================
// 8. PANTALLA DE DETALLE DEL MODELO
// ============================================================================

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun PantallaDetalle(
    tenis: Tenis,
    onAgregarAlCarrito: (String) -> Unit,
    onAbrirCarrito: () -> Unit,
    onIrInicio: () -> Unit,
    cantidadEnCarrito: Int,
    onRegresar: () -> Unit
) {
    var tallaSeleccionada by rememberSaveable(tenis.id) {
        mutableStateOf(tenis.tallas.firstOrNull() ?: "")
    }
    var mensajeAgregado by remember(tenis.id) { mutableStateOf<String?>(null) }

    val sePuedeComprar = tenis.disponibilidad != Disponibilidad.AGOTADO

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 44.dp, vertical = 20.dp)
    ) {
        EncabezadoSoleVault(
            cantidadEnCarrito = cantidadEnCarrito,
            onAbrirCarrito = onAbrirCarrito,
            onIrInicio = onIrInicio,
            compacto = true,
            mostrarBotonInicio = false
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            ImagenTenis(
                tenis = tenis,
                modifier = Modifier
                    .weight(0.82f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(24.dp))
            )

            Column(
                modifier = Modifier
                    .weight(1.28f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = tenis.nombre,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1
                )

                Text(
                    text = "Categoría: ${tenis.categoria.etiqueta}",
                    fontSize = 19.sp,
                    color = Color(0xFF00E5FF)
                )

                Text(
                    text = formatearPrecio(tenis.precio),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                Text(
                    text = "Talla elegida: $tallaSeleccionada MX",
                    fontSize = 18.sp,
                    color = Color(0xFFB0B0BC)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    tenis.tallas.forEach { talla ->
                        var enFoco by remember { mutableStateOf(false) }
                        val esSeleccionada = talla == tallaSeleccionada

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(11.dp))
                                .onFocusChanged { enFoco = it.isFocused }
                                .clickable {
                                    tallaSeleccionada = talla
                                    mensajeAgregado = null
                                }
                                .background(
                                    if (esSeleccionada) Color(0xFF00E5FF)
                                    else Color(0xFF2A2A35)
                                )
                                .border(
                                    width = if (enFoco) 3.dp else 0.dp,
                                    color = Color.White,
                                    shape = RoundedCornerShape(11.dp)
                                )
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = talla,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                color = if (esSeleccionada) Color.Black else Color.White
                            )
                        }
                    }
                }

                Text(
                    text = tenis.descripcion,
                    fontSize = 18.sp,
                    lineHeight = 25.sp,
                    color = Color(0xFFE0E0E8)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(tenis.disponibilidad.color)
                    )
                    Text(
                        text = "  ${tenis.disponibilidad.etiqueta}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = tenis.disponibilidad.color
                    )
                }

                if (mensajeAgregado != null) {
                    Text(
                        text = mensajeAgregado!!,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF4CAF50)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Button(
                        onClick = {
                            if (sePuedeComprar && tallaSeleccionada.isNotEmpty()) {
                                onAgregarAlCarrito(tallaSeleccionada)
                                mensajeAgregado = "Agregado: ${tenis.nombre} (Talla $tallaSeleccionada MX)"
                            }
                        },
                        enabled = sePuedeComprar,
                        shape = ButtonDefaults.shape(shape = RoundedCornerShape(14.dp)),
                        colors = ButtonDefaults.colors(
                            containerColor = Color(0xFF00E5FF),
                            contentColor = Color.Black,
                            focusedContainerColor = Color.White,
                            focusedContentColor = Color.Black,
                            disabledContainerColor = Color(0xFF3A3A46),
                            disabledContentColor = Color(0xFF8E8E9A)
                        ),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text(
                            text = if (sePuedeComprar) "Agregar al Carrito" else "Agotado",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 18.dp)
                        )
                    }

                    Button(
                        onClick = onRegresar,
                        shape = ButtonDefaults.shape(shape = RoundedCornerShape(14.dp)),
                        colors = ButtonDefaults.colors(
                            containerColor = Color(0xFF2A2A35),
                            contentColor = Color.White,
                            focusedContainerColor = Color.White,
                            focusedContentColor = Color.Black
                        ),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text(
                            text = "Regresar",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 18.dp)
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// 9. PANTALLA DEL CARRITO DE COMPRAS
// ============================================================================

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun PantallaCarrito(
    items: List<ItemCarrito>,
    onEliminar: (Int) -> Unit,
    onVaciar: () -> Unit,
    onRegresar: () -> Unit
) {
    val total = items.sumOf { it.tenis.precio }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 48.dp, vertical = 28.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black)
                        .border(2.dp, Color(0xFF00E5FF), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "SV",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }

                Text(
                    text = "Carrito de SoleVault",
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Button(
                onClick = onRegresar,
                shape = ButtonDefaults.shape(shape = RoundedCornerShape(16.dp)),
                colors = ButtonDefaults.colors(
                    containerColor = Color(0xFF00E5FF),
                    contentColor = Color.Black,
                    focusedContainerColor = Color.White,
                    focusedContentColor = Color.Black
                ),
                modifier = Modifier.height(58.dp)
            ) {
                Text(
                    text = "Seguir Explorando",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (items.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Tu carrito está vacío. Selecciona un tenis y agrega tu talla.",
                    fontSize = 24.sp,
                    color = Color(0xFFB0B0BC)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                itemsIndexed(items) { indice, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF1A1A22))
                            .padding(horizontal = 24.dp, vertical = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = item.tenis.nombre,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Talla: ${item.talla} MX  •  ${item.tenis.categoria.etiqueta}",
                                fontSize = 18.sp,
                                color = Color(0xFFB0B0BC)
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            Text(
                                text = formatearPrecio(item.tenis.precio),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF00E5FF)
                            )

                            Button(
                                onClick = { onEliminar(indice) },
                                shape = ButtonDefaults.shape(shape = RoundedCornerShape(12.dp)),
                                colors = ButtonDefaults.colors(
                                    containerColor = Color(0xFF2D2327),
                                    contentColor = Color(0xFFFF8A80),
                                    focusedContainerColor = Color(0xFFE53935),
                                    focusedContentColor = Color.White
                                ),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text(
                                    text = "Quitar",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF1A1A22))
                .padding(horizontal = 28.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Total estimado:",
                    fontSize = 24.sp,
                    color = Color(0xFFB0B0BC)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = formatearPrecio(total),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF00E5FF)
                )
            }

            if (items.isNotEmpty()) {
                Button(
                    onClick = onVaciar,
                    shape = ButtonDefaults.shape(shape = RoundedCornerShape(14.dp)),
                    colors = ButtonDefaults.colors(
                        containerColor = Color(0xFF2A2A35),
                        contentColor = Color.White,
                        focusedContainerColor = Color.White,
                        focusedContentColor = Color.Black
                    ),
                    modifier = Modifier.height(54.dp)
                ) {
                    Text(
                        text = "Vaciar Carrito",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

// ============================================================================
// UTILIDADES
// ============================================================================

fun formatearPrecio(precio: Double): String =
    String.format(Locale("es", "MX"), "$%,.0f MXN", precio)