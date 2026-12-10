package br.com.motorista;
import android.app.*; import android.content.*; import android.location.*; import android.os.*;
public class GpsService extends Service implements LocationListener {
 LocationManager lm; Location last; android.content.SharedPreferences p;
 public IBinder onBind(Intent i){return null;}
 public int onStartCommand(Intent i,int f,int s){
 p=getSharedPreferences("motorista",0);
 NotificationManager nm=getSystemService(NotificationManager.class); nm.createNotificationChannel(new NotificationChannel("gps","Jornada ativa",NotificationManager.IMPORTANCE_LOW));
 PendingIntent pi=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE);
 startForeground(1,new Notification.Builder(this,"gps").setContentTitle("Jornada em andamento").setContentText("Registrando distância pelo GPS").setSmallIcon(android.R.drawable.ic_menu_mylocation).setContentIntent(pi).setOngoing(true).build());
 if(!p.getString("state","").equals("running")){stopSelf();return START_NOT_STICKY;}
 lm=getSystemService(LocationManager.class); last=null;
 try {lm.removeUpdates(this);lm.requestLocationUpdates(LocationManager.GPS_PROVIDER,3000,5,this);}catch(SecurityException|IllegalArgumentException e){p.edit().putString("gpsError","GPS indisponível: confira permissões e localização").apply();}
 return START_STICKY;
 }
 public void onLocationChanged(Location l){if(!p.getString("state","").equals("running")){last=null;return;} if(l.getAccuracy()>35)return; if(last!=null){float d=last.distanceTo(l);long dt=l.getElapsedRealtimeNanos()-last.getElapsedRealtimeNanos(); if(d>=5&&dt>0&&d/(dt/1e9)<60){p.edit().putFloat("meters",p.getFloat("meters",0)+d).apply();}}last=l;p.edit().putString("gpsError","").apply();}
 public void onProviderEnabled(String s){} public void onProviderDisabled(String s){if(p!=null)p.edit().putString("gpsError","GPS desligado").apply();} public void onStatusChanged(String s,int a,Bundle b){}
 public void onDestroy(){if(lm!=null)lm.removeUpdates(this);super.onDestroy();}
}
