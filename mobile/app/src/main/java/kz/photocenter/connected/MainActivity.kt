package kz.photocenter.connected

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.*
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import java.net.URI

class MainActivity : ComponentActivity() {
    private lateinit var root: LinearLayout
    private lateinit var web: WebView
    private lateinit var status: TextView
    private var endpoint: String? = null
    private var picker: ValueCallback<Array<Uri>>? = null
    private val green = Color.rgb(23,61,48)
    private val prefs by lazy { getSharedPreferences("connection", MODE_PRIVATE) }
    private var language: String
        get() = prefs.getString("language", "ru") ?: "ru"
        set(value) { prefs.edit().putString("language", value).apply() }
    private fun tr(ru: String, kk: String, en: String) = when(language) { "kk" -> kk; "en" -> en; else -> ru }
    private fun languageRow(onChanged: () -> Unit) = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        listOf("kk" to "ҚАЗ", "ru" to "РУС", "en" to "ENG").forEach { (code,label) ->
            addView(button(label) { language=code; onChanged() }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }
    }
    private val scan = registerForActivityResult(ScanContract()) { r ->
        r.contents?.let { connect(it) }
    }
    private val file = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        picker?.onReceiveValue(uri?.let { arrayOf(it) }); picker = null
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setBackgroundColor(Color.rgb(248,250,245)) }
        setContentView(root)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view,insets ->
            val bars=insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime=insets.getInsets(WindowInsetsCompat.Type.ime())
            view.setPadding(bars.left,bars.top,bars.right,maxOf(bars.bottom,ime.bottom)); insets
        }
        onBackPressedDispatcher.addCallback(this,object: OnBackPressedCallback(true){override fun handleOnBackPressed(){if(::web.isInitialized&&web.parent!=null&&web.canGoBack())web.goBack() else if(endpoint!=null)showConnection() else finish()}})
        showConnection()
    }
    private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
    private fun button(label:String,action:()->Unit)=Button(this).apply{text=label;isAllCaps=false;setOnClickListener{action()}}
    private fun normalize(value:String):String? = try {
        val raw=value.trim().let{if(it.contains("://"))it else "http://$it"}
        val u=URI(raw);val host=u.host.orEmpty();val octets=host.split('.').mapNotNull{it.toIntOrNull()}
        val local=octets.size==4&&octets.all{it in 0..255}&&(octets[0]==10||octets[0]==192&&octets[1]==168||octets[0]==172&&octets[1] in 16..31||octets[0]==127)
        if(u.scheme !in listOf("http","https")||!local||u.userInfo!=null||u.query!=null||u.fragment!=null||u.path !in listOf("","/")||u.port !in 1..65535)null else "${u.scheme}://$host:${u.port}"
    }catch(_:Exception){null}
    private fun showConnection(){
        if(::web.isInitialized&&web.parent!=null){root.removeView(web);web.stopLoading();web.destroy()}
        endpoint=null; root.removeAllViews()
        val scroll=ScrollView(this); val col=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(24),dp(32),dp(24),dp(24))};scroll.addView(col);root.addView(scroll)
        col.addView(languageRow { showConnection() }); col.addView(TextView(this).apply{text=tr("фотоцентр.","фотоорталық.","photocenter.");textSize=34f;setTextColor(green)})
        col.addView(TextView(this).apply{text=tr("Подключение к рабочему пространству\nТелефон и ноутбук должны быть в одной сети Wi-Fi.","Жұмыс кеңістігіне қосылу\nТелефон мен ноутбук бір Wi-Fi желісінде болуы керек.","Connect to workspace\nPhone and laptop must be on the same Wi-Fi network.");textSize=16f;setPadding(0,dp(12),0,dp(24))})
        val input=EditText(this).apply{hint="http://192.168.1.10:3000";setSingleLine(true);setText(prefs.getString("url",""));inputType=android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_URI}
        col.addView(input);col.addView(button(tr("Подключиться","Қосылу","Connect")){connect(input.text.toString())})
        col.addView(button(tr("Сканировать QR-код","QR-кодты сканерлеу","Scan QR code")){scan.launch(ScanOptions().setDesiredBarcodeFormats(ScanOptions.QR_CODE).setPrompt(tr("Наведите камеру на QR-код фотоцентра","Камераны фотоорталықтың QR-кодына бағыттаңыз","Point the camera at the PhotoCenter QR code")).setBeepEnabled(false).setOrientationLocked(false))})
        col.addView(button(tr("Подключить эмулятор","Эмуляторды қосу","Connect emulator")){connect("http://10.0.2.2:3000")})
        status=TextView(this).apply{setTextColor(Color.rgb(157,49,38));textSize=14f};col.addView(status)
    }
    private fun connect(raw:String){
        val url=normalize(raw);if(url==null){if(::status.isInitialized)status.text=tr("Введите локальный IPv4 с портом, например http://192.168.1.10:3000","Жергілікті IPv4 мекенжайын портпен енгізіңіз, мысалы http://192.168.1.10:3000","Enter a local IPv4 address with port, e.g. http://192.168.1.10:3000");return}
        endpoint=url;prefs.edit().putString("url",url).apply();root.removeAllViews()
        val bar=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;setBackgroundColor(green)}
        val title=TextView(this).apply{text=tr("фотоцентр.","фотоорталық.","photocenter.");textSize=18f;setTextColor(Color.WHITE);setPadding(dp(14),dp(14),0,0)};bar.addView(title,LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));val serverButton=button(tr("Сервер","Сервер","Server")){showConnection()};bar.addView(serverButton);root.addView(bar)
        web=WebView(this).apply{
            addJavascriptInterface(object { @JavascriptInterface fun setLanguage(code:String) { if(code in listOf("ru","kk","en")) runOnUiThread { language=code; title.text=tr("фотоцентр.","фотоорталық.","photocenter."); serverButton.text=tr("Сервер","Сервер","Server") } } }, "PcLanguage")
            settings.javaScriptEnabled=true;settings.domStorageEnabled=true;settings.allowFileAccess=false;settings.allowContentAccess=true;settings.mixedContentMode=WebSettings.MIXED_CONTENT_NEVER_ALLOW
            CookieManager.getInstance().setAcceptCookie(true);CookieManager.getInstance().setAcceptThirdPartyCookies(this,false)
            webViewClient=object:WebViewClient(){
                override fun shouldOverrideUrlLoading(view:WebView,request:WebResourceRequest):Boolean {val u=request.url;return "${u.scheme}://${u.host}:${u.port}"!=url}
                override fun onReceivedError(view:WebView,request:WebResourceRequest,error:WebResourceError){if(request.isForMainFrame)AlertDialog.Builder(this@MainActivity).setTitle(tr("Нет соединения","Байланыс жоқ","No connection")).setMessage(tr("Проверьте сервер, Wi-Fi, IP-адрес и брандмауэр Windows.","Серверді, Wi-Fi, IP мекенжайын және Windows брандмауэрін тексеріңіз.","Check the server, Wi-Fi, IP address and Windows firewall.")).setPositiveButton(tr("Настройки","Баптаулар","Settings")){_,_->showConnection()}.setNegativeButton(tr("Повторить","Қайталау","Retry")){_,_->view.reload()}.show()}
            }
            webChromeClient=object:WebChromeClient(){override fun onShowFileChooser(view:WebView,callback:ValueCallback<Array<Uri>>,params:FileChooserParams):Boolean{picker?.onReceiveValue(null);picker=callback;file.launch("image/*");return true}}
        }
        root.addView(web,LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,0,1f));web.loadUrl("$url/workspace.html?lang=$language")
    }
    override fun onDestroy(){picker?.onReceiveValue(null);if(::web.isInitialized&&web.parent!=null){root.removeView(web);web.destroy()};super.onDestroy()}
}
