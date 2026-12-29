package com.afa.spatialaudio
import android.app.Activity
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import android.speech.tts.TextToSpeech
import java.util.Locale
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions

class MainActivity:Activity(){
 companion object{init{System.loadLibrary("afa_audio")}}
 private external fun nativeStatus():String
 private external fun nativeStartAudio():Boolean
 private external fun nativeStopAudio()
 private external fun nativeSetBand(band:Int,gainDb:Float):Boolean
 private external fun nativeApplyGenre(index:Int):Boolean
 private lateinit var status:TextView
 private lateinit var playButton:Button
 private lateinit var edgeGlow:EdgeGlowView
 private var isPlaying=false
 private var selectedGenre=0
 private lateinit var sourceLanguageSpinner:Spinner
 private lateinit var targetLanguageSpinner:Spinner
 private lateinit var translationInput:EditText
 private lateinit var translationOutput:TextView
 private lateinit var translationStatus:TextView
 private var activeTranslator:Translator?=null
 private var tts:TextToSpeech?=null
 private var ttsReady=false
 private var lastTranslationTargetTag:String?=null
 private val gains=FloatArray(7)
 private val manualTouched=BooleanArray(7)
 private val genres=listOf("Worship","Praise","Gospel","Reggae","Igbo Highlife","Afrobeat","Afrobeats","Amapiano","Afro-fusion","Hip-hop","R&B","Acoustic","Choir","Spoken word","Classical","Custom / Flat")
 private val labels=listOf("Deep sub-bass · 20 Hz","Sub-bass · 40 Hz","Bass · 120 Hz","Low mids · 350 Hz","Midrange · 1 kHz","Presence · 4 kHz","Treble · 12 kHz")
 override fun onCreate(savedInstanceState:Bundle?){
  super.onCreate(savedInstanceState)
  window.statusBarColor=Color.rgb(8,13,25);window.navigationBarColor=Color.rgb(8,13,25)
  val frame=FrameLayout(this).apply{setBackgroundColor(Color.rgb(8,13,25))}
  val scroll=ScrollView(this)
  val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(22,28,22,34)}
  root.addView(TextView(this).apply{text="AFA AUDIO LAB";textSize=12f;letterSpacing=.22f;setTextColor(Color.rgb(91,190,255))})
  root.addView(TextView(this).apply{text="SPATIAL AUDIO";textSize=27f;typeface=Typeface.create("sans-serif",Typeface.BOLD);setTextColor(Color.WHITE);setPadding(0,3,0,0)})
  root.addView(TextView(this).apply{text="Your sound. Your stage. Your space.";textSize=13f;setTextColor(Color.rgb(158,176,202));setPadding(0,4,0,18)})
  val statusCard=card()
  status=TextView(this).apply{text=nativeStatus();textSize=13f;setTextColor(Color.rgb(188,211,235));setPadding(8,8,8,8)}
  statusCard.addView(status);root.addView(statusCard)

  root.addView(section("WORK INTERPRETER","Text translation for teams working across Nigeria, India, Brazil and South Africa."))
  val languageLabels=LanguageCatalog.languages.map{it.label}
  val interpreterCard=card()
  interpreterCard.addView(TextView(this).apply{text="SOURCE LANGUAGE";textSize=11f;setTextColor(Color.rgb(120,190,240))})
  sourceLanguageSpinner=Spinner(this).apply{adapter=ArrayAdapter(this@MainActivity,android.R.layout.simple_spinner_dropdown_item,languageLabels)}
  sourceLanguageSpinner.setSelection(LanguageCatalog.languages.indexOfFirst{it.tag=="en"})
  interpreterCard.addView(sourceLanguageSpinner)
  interpreterCard.addView(TextView(this).apply{text="TARGET LANGUAGE";textSize=11f;setTextColor(Color.rgb(120,190,240));setPadding(0,10,0,0)})
  targetLanguageSpinner=Spinner(this).apply{adapter=ArrayAdapter(this@MainActivity,android.R.layout.simple_spinner_dropdown_item,languageLabels)}
  targetLanguageSpinner.setSelection(LanguageCatalog.languages.indexOfFirst{it.tag=="pt"})
  interpreterCard.addView(targetLanguageSpinner)
  translationInput=EditText(this).apply{
   hint="Type or paste a work instruction, message or question"
   minLines=3;gravity=android.view.Gravity.TOP
   setTextColor(Color.WHITE);setHintTextColor(Color.rgb(125,145,170))
   setBackground(rounded(Color.rgb(11,20,35),12));setPadding(12,12,12,12)
  }
  interpreterCard.addView(translationInput)
  interpreterCard.addView(Button(this).apply{
   text="Prepare language pair";setTextColor(Color.WHITE)
   background=rounded(Color.rgb(22,105,168),12)
   setOnClickListener{prepareLanguagePair()}
  })
  interpreterCard.addView(Button(this).apply{
   text="Translate text";setTextColor(Color.WHITE)
   background=rounded(Color.rgb(22,105,168),12)
   setOnClickListener{translateWorkText()}
  })
  translationStatus=TextView(this).apply{
   text="Choose languages, then prepare their on-device translation models. Model downloads require internet; translation runs on-device after download."
   textSize=12f;setTextColor(Color.rgb(160,185,210));setPadding(4,8,4,8)
  }
  interpreterCard.addView(translationStatus)
  val invalidateLanguagePair=object:AdapterView.OnItemSelectedListener{
   override fun onNothingSelected(parent:AdapterView<*>?){}
   override fun onItemSelected(parent:AdapterView<*>?,view:View?,position:Int,id:Long){
    activeTranslator?.close();activeTranslator=null;lastTranslationTargetTag=null
    translationStatus.text="Language pair changed. Prepare the new pair before translating."
   }
  }
  sourceLanguageSpinner.onItemSelectedListener=invalidateLanguagePair
  targetLanguageSpinner.onItemSelectedListener=invalidateLanguagePair
  translationOutput=TextView(this).apply{
   text="Translation will appear here.";textSize=16f;setTextColor(Color.WHITE)
   setPadding(10,12,10,12);background=rounded(Color.rgb(11,20,35),12)
  }
  interpreterCard.addView(translationOutput)
  interpreterCard.addView(Button(this).apply{
   text="Speak translated text";setTextColor(Color.WHITE)
   background=rounded(Color.rgb(38,86,116),12)
   setOnClickListener{speakTranslation()}
  })
  root.addView(interpreterCard)
  tts=TextToSpeech(this){result->ttsReady=result==TextToSpeech.SUCCESS}
  root.addView(section("GENRE SOUND PROFILES","EQ starting points for different musical styles."))
  val spinner=Spinner(this).apply{adapter=ArrayAdapter(this@MainActivity,android.R.layout.simple_spinner_dropdown_item,genres)}
  val genreCard=card();genreCard.addView(spinner);root.addView(genreCard)
  spinner.setSelection(0)
  spinner.onItemSelectedListener=object:AdapterView.OnItemSelectedListener{
   override fun onNothingSelected(parent:AdapterView<*>?){}
   override fun onItemSelected(parent:AdapterView<*>?,view:View?,position:Int,id:Long){
    selectedGenre=position
    if(isPlaying){status.text=if(nativeApplyGenre(position))"EQ profile active: "+genres[position] else "Unable to apply EQ profile"}
    else status.text="Selected profile: "+genres[position]+" · start audio to audition"
   }
  }
  root.addView(section("AUDIO ENGINE","Low-latency stereo output · EQ · digital peak protection"))
  playButton=Button(this).apply{text="Start calibration audio";setTextColor(Color.WHITE);background=rounded(Color.rgb(22,105,168),14);setOnClickListener{toggleAudio()}}
  root.addView(playButton)
  root.addView(section("SEVEN-BAND EQUALIZER","Manual control · ±9 dB per band"))
  val eqCard=card()
  labels.forEachIndexed{index,label->
   val value=TextView(this).apply{text="$label · 0.0 dB";textSize=13f;setTextColor(Color.rgb(222,232,246));setPadding(3,9,3,0)}
   eqCard.addView(value)
   eqCard.addView(SeekBar(this).apply{
    max=36;progress=18;contentDescription=label
    setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
     override fun onProgressChanged(bar:SeekBar?,p:Int,fromUser:Boolean){
      val db=(p-18)*.5f;gains[index]=db
      if(fromUser)manualTouched[index]=true
      val applied=if(isPlaying)nativeSetBand(index,db) else false
      value.text=label+" · "+String.format(java.util.Locale.US,"%.1f",db)+" dB"+if(isPlaying&&!applied)" · unavailable" else ""
     }
     override fun onStartTrackingTouch(bar:SeekBar?){}
     override fun onStopTrackingTouch(bar:SeekBar?){}
    })
   })
  }
  root.addView(eqCard)
  root.addView(section("AMBIENT EDGE LIGHT","Optional illuminated frame. Turn it off whenever you prefer."))
  val glowSwitch=Switch(this).apply{text="Surrounding light";setTextColor(Color.WHITE);isChecked=false;setOnCheckedChangeListener{_,enabled->edgeGlow.glowActive=enabled}}
  root.addView(glowSwitch)
  root.addView(section("STUDIO ROADMAP","Local music player · vocal recording · microphone noise control · stem separation · live pitch and chord tracking · AI accompanist · multilingual interpreter."))
  root.addView(TextView(this).apply{text="This build currently provides calibration output and tonal EQ profiles. It does not yet process WhatsApp or other apps' call microphones. See the GitHub integration guide for the Android routing limits and supported alternatives.";textSize=12f;setTextColor(Color.rgb(145,164,190));setPadding(4,12,4,8)})
  scroll.addView(root);frame.addView(scroll)
  edgeGlow=EdgeGlowView(this).apply{glowActive=false;isClickable=false}
  frame.addView(edgeGlow,FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,FrameLayout.LayoutParams.MATCH_PARENT))
  setContentView(frame)
 }
 private fun section(title:String,subtitle:String):View{
  val box=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(2,22,2,10)}
  box.addView(TextView(this).apply{text=title;textSize=13f;letterSpacing=.08f;setTextColor(Color.rgb(105,190,255))})
  box.addView(TextView(this).apply{text=subtitle;textSize=12f;setTextColor(Color.rgb(143,160,187));setPadding(0,3,0,0)})
  return box
 }
 private fun card()=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(14,12,14,12);background=rounded(Color.rgb(17,27,45),18)}
 private fun rounded(color:Int,radius:Int)=GradientDrawable().apply{setColor(color);cornerRadius=radius.toFloat();setStroke(1,Color.rgb(37,57,82))}
 private fun toggleAudio(){
  if(isPlaying){nativeStopAudio();isPlaying=false;status.text=nativeStatus();playButton.text="Start calibration audio";return}
  if(nativeStartAudio()){
   isPlaying=true
   nativeApplyGenre(selectedGenre)
   gains.forEachIndexed{index,db->if(manualTouched[index])nativeSetBand(index,db)}
   status.text=nativeStatus()+" · "+genres[selectedGenre]
   playButton.text="Stop calibration audio"
  }else status.text="Audio stream could not start. Check the output device."
 }
 override fun onPause(){if(isPlaying){nativeStopAudio();isPlaying=false};super.onPause()}
 override fun onDestroy(){
  activeTranslator?.close()
  tts?.stop()
  tts?.shutdown()
  super.onDestroy()
 }
 private fun selectedSourceLanguage()=LanguageCatalog.languages[sourceLanguageSpinner.selectedItemPosition]
 private fun selectedTargetLanguage()=LanguageCatalog.languages[targetLanguageSpinner.selectedItemPosition]
 private fun prepareLanguagePair(){
  val source=selectedSourceLanguage()
  val target=selectedTargetLanguage()
  if(source.tag==target.tag){translationStatus.text="Choose two different languages.";return}
  if(!source.mlKitTranslationSupported||!target.mlKitTranslationSupported){
   activeTranslator?.close();activeTranslator=null
   val missing=listOf(source,target).filter{!it.mlKitTranslationSupported}.joinToString{it.name}
   translationStatus.text="$missing is listed, but the current on-device text translator has no model for it. Another verified engine is required."
   return
  }
  val sourceCode=TranslateLanguage.fromLanguageTag(source.tag)
  val targetCode=TranslateLanguage.fromLanguageTag(target.tag)
  if(sourceCode==null||targetCode==null){translationStatus.text="This language pair is not available in the installed translation SDK.";return}
  activeTranslator?.close()
  val options=TranslatorOptions.Builder().setSourceLanguage(sourceCode).setTargetLanguage(targetCode).build()
  val translator=Translation.getClient(options)
  activeTranslator=translator
  translationStatus.text="Preparing "+source.name+" to "+target.name+" model. Keep internet available until download completes."
  translator.downloadModelIfNeeded(DownloadConditions.Builder().build())
   .addOnSuccessListener{
    if(activeTranslator===translator)translationStatus.text="READY: "+source.name+" to "+target.name+". Translation can now work offline."
   }
   .addOnFailureListener{error->
    if(activeTranslator===translator)translationStatus.text="Model download failed: "+(error.localizedMessage ?: "check internet and try again")
   }
 }
 private fun translateWorkText(){
  val text=translationInput.text.toString().trim()
  if(text.isEmpty()){translationStatus.text="Enter or paste a work message first.";return}
  val translator=activeTranslator
  if(translator==null){translationStatus.text="Prepare a supported language pair before translating.";return}
  translationStatus.text="Translating on this device…"
  translator.translate(text)
   .addOnSuccessListener{result->
    translationOutput.text=result
    lastTranslationTargetTag=selectedTargetLanguage().tag
    translationStatus.text="Translation complete. Verify technical terms, measurements and safety instructions with a qualified bilingual colleague."
   }
   .addOnFailureListener{error->translationStatus.text="Translation failed: "+(error.localizedMessage ?: "prepare the language pair again")}
 }
 private fun speakTranslation(){
  val text=translationOutput.text.toString()
  if(text.isBlank()||text=="Translation will appear here."){translationStatus.text="Translate a message before using speech.";return}
  if(!ttsReady){translationStatus.text="Text-to-speech is not ready on this phone yet.";return}
  val locale=Locale.forLanguageTag(lastTranslationTargetTag ?: selectedTargetLanguage().tag)
  val result=tts?.setLanguage(locale) ?: TextToSpeech.ERROR
  if(result==TextToSpeech.LANG_MISSING_DATA||result==TextToSpeech.LANG_NOT_SUPPORTED){
   translationStatus.text="This phone has no installed speech voice for "+selectedTargetLanguage().name+". Text translation may still work."
   return
  }
  tts?.speak(text,TextToSpeech.QUEUE_FLUSH,null,"afa-work-translation")
 }
 private class EdgeGlowView(context:android.content.Context):View(context){
  var glowActive=false
   set(value){field=value;invalidate()}
  private val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply{style=Paint.Style.STROKE;strokeWidth=4f}
  override fun onDraw(canvas:Canvas){
   super.onDraw(canvas);if(!glowActive)return
   val inset=8f;paint.color=Color.argb(225,55,175,255);paint.setShadowLayer(17f,0f,0f,Color.rgb(35,135,255))
   canvas.drawRoundRect(RectF(inset,inset,width-inset,height-inset),25f,25f,paint);paint.clearShadowLayer()
  }
 }
}
