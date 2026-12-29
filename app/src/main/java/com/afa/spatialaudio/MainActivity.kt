package com.afa.spatialaudio
import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
class MainActivity:Activity(){
 companion object{init{System.loadLibrary("afa_audio")}}
 private external fun nativeStatus():String
 private external fun nativeStartAudio():Boolean
 private external fun nativeStopAudio()
 private external fun nativeSetBand(band:Int,gainDb:Float):Boolean
 private lateinit var status:TextView
 private lateinit var playButton:Button
 private var isPlaying=false
 private val gains=FloatArray(7)
 private val labels=listOf("Deep sub-bass · 20 Hz","Sub-bass · 40 Hz","Bass · 120 Hz","Low mids · 350 Hz","Midrange · 1 kHz","Presence · 4 kHz","Treble · 12 kHz")
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.TOP;setPadding(28,36,28,24)}
 root.addView(TextView(this).apply{text="AFA SPATIAL AUDIO";textSize=24f});root.addView(TextView(this).apply{text="Native Oboe output prototype · v0.2.1";textSize=14f})
 status=TextView(this).apply{text=nativeStatus();textSize=13f;setPadding(0,18,0,12)};root.addView(status)
 playButton=Button(this).apply{text="Play 20 Hz calibration tone";setOnClickListener{toggleTone()}};root.addView(playButton)
 root.addView(TextView(this).apply{text="\nSEVEN-BAND EQUALIZER · ±9 dB";textSize=18f})
 labels.forEachIndexed{index,label->val value=TextView(this).apply{text="$label · 0.0 dB";textSize=15f};root.addView(value);root.addView(SeekBar(this).apply{max=36;progress=18;contentDescription=label;setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{override fun onProgressChanged(s:SeekBar?,p:Int,fromUser:Boolean){val db=(p-18)*.5f;gains[index]=db;val applied=if(isPlaying)nativeSetBand(index,db) else false;value.text="$label · $db dB"+(if(applied)"" else " · start audio to apply")};override fun onStartTrackingTouch(s:SeekBar?){};override fun onStopTrackingTouch(s:SeekBar?){}})})}
 root.addView(TextView(this).apply{text="\nOutput protection: stereo-linked peak limiter · 0.92 full-scale ceiling. The prototype outputs a low-level 20 Hz calibration tone through Oboe and the seven-band EQ. It does not yet play music files or modify audio from other apps. Use low volume; 20 Hz may be inaudible on many earbuds.";textSize=12f});setContentView(root)}
 private fun toggleTone(){
  if(isPlaying){nativeStopAudio();isPlaying=false;status.text=nativeStatus();playButton.text="Play 20 Hz calibration tone";return}
  if(nativeStartAudio()){
   gains.forEachIndexed{index,db->nativeSetBand(index,db)}
   isPlaying=true;status.text=nativeStatus();playButton.text="Stop calibration tone"
  }else{status.text="Audio stream could not start. Check output device and Android compatibility."}
 }
 override fun onPause(){nativeStopAudio();isPlaying=false;super.onPause()}
}
