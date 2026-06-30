// ================= MAP INIT =================

var map = L.map('map').setView([22.9734,78.6569],6);

L.tileLayer(
'https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png'
).addTo(map);

var userLat = null;
var userLng = null;

// ================= USER LOCATION =================

if(navigator.geolocation){

navigator.geolocation.getCurrentPosition(function(pos){

userLat = pos.coords.latitude;
userLng = pos.coords.longitude;

L.marker([userLat,userLng])
.addTo(map)
.bindPopup("📍 You are here")
.openPopup();

});

}

// ================= COLOR =================

function getColor(severity){

if(severity === "HIGH") return "red";
if(severity === "MEDIUM") return "orange";
return "yellow";

}

// ================= DISTANCE =================

function getDistance(lat1, lon1, lat2, lon2){

var R = 6371;

var dLat = (lat2-lat1) * Math.PI/180;
var dLon = (lon2-lon1) * Math.PI/180;

var a =
Math.sin(dLat/2)*Math.sin(dLat/2)+
Math.cos(lat1*Math.PI/180)*
Math.cos(lat2*Math.PI/180)*
Math.sin(dLon/2)*Math.sin(dLon/2);

var c = 2*Math.atan2(Math.sqrt(a),Math.sqrt(1-a));

return R*c;

}

// ================= LOAD DATA =================

function loadDisasters(){

Promise.all([
fetch("/api/disasters").then(res => res.json()),
fetch("/api/smart-disasters").then(res => res.json())
])

.then(([userData, apiData]) => {

map.eachLayer(layer => {
if(layer instanceof L.Marker || layer instanceof L.CircleMarker){
map.removeLayer(layer);
}
});

// user marker again

if(userLat && userLng){

L.marker([userLat,userLng])
.addTo(map)
.bindPopup("📍 You");

}

// ================= USER DATA =================

userData.forEach(d => {

L.marker([d.latitude, d.longitude])
.addTo(map)
.bindPopup(
"👤 USER REPORT<br>"+
d.disasterType+"<br>"+
d.locationName
);

});

// ================= API DATA =================

apiData.forEach(d => {

var marker = L.circleMarker(
[d.latitude, d.longitude],
{
radius:8,
color:getColor(d.severity)
}
).addTo(map);

marker.bindPopup(
"🚨 DISASTER<br>"+
d.disasterType+"<br>"+
d.location
);

// nearest alert

if(userLat && userLng){

var dist = getDistance(
userLat,userLng,
d.latitude,d.longitude
);

if(dist < 50){

alert("🚨 Nearby Disaster!\n"+
d.disasterType+" at "+d.location+
"\nDistance: "+Math.round(dist)+" km");

}

}

});

});

}

// ================= LIVE UPDATE =================

loadDisasters();

setInterval(loadDisasters,10000);

// ================= FIRE DEMO =================

var firePoints = [
[23.5,77.2],
[28.6,77.2],
[19.0,72.8]
];

firePoints.forEach(p => {

L.circleMarker(p,{
radius:10,
color:"red",
fillOpacity:0.5
})
.addTo(map)
.bindPopup("🔥 Satellite Fire");

});