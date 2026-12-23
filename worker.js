const TG = "https://api.telegram.org";

const LANGS = {
  bg:"Български",en:"English",de:"Deutsch",fr:"Français",es:"Español",it:"Italiano",vi:"Tiếng Việt",
  zh:"中文（简体）","zh-TW":"中文（繁體）",ru:"Русский",uk:"Українська",pl:"Polski",cs:"Čeština",sk:"Slovenčina",
  sl:"Slovenščina",hr:"Hrvatski",sr:"Српски",ro:"Română",hu:"Magyar",el:"Ελληνικά",tr:"Türkçe",ar:"العربية",
  he:"עברית",fa:"فارسی",hi:"हिन्दी",bn:"বাংলা",ur:"اردو",th:"ไทย",id:"Bahasa Indonesia",ms:"Bahasa Melayu",
  ja:"日本語",ko:"한국어",pt:"Português",nl:"Nederlands",sv:"Svenska",no:"Norsk",da:"Dansk",fi:"Suomi",
  is:"Íslenska",et:"Eesti",lv:"Latviešu",lt:"Lietuvių",sw:"Kiswahili",af:"Afrikaans",fil:"Filipino",ca:"Català",
  eu:"Euskara",sq:"Shqip"
};
const ALIASES = {"zh-cn":"zh","zh-hans":"zh","zh-tw":"zh-TW","zh-hant":"zh-TW"};
const T = {
  welcome:"Добре дошли в МЕТЕО БЪЛГАРИЯ / WORLD WEATHER! Изберете информация. Този бот беше създаден с много любов и желание от Георги Захариев – България 🇧🇬",
  today:"🌤️ Времето днес",tomorrow:"📅 Времето утре",week:"📆 Прогноза за 7 дни",barometer:"🌡️ Барометър",
  horoscope:"♈ Хороскоп",language:"🌐 Език",alarm:"⏰ Аларма",location:"📍 Сподели местоположение",
  askLocation:"Изпратете местоположението си чрез бутона по-долу.",chooseLanguage:"Изберете език:",saved:"Езикът е сменен.",
  chooseSign:"Изберете зодия:",todayTitle:"Днес",tomorrowTitle:"Утре",weekTitle:"Прогноза за 7 дни",
  barometerTitle:"Барометър – атмосферно налягане",feels:"Усеща се като",humidity:"Влажност",wind:"Вятър",
  precip:"Валежи",pressure:"Атмосферно налягане",pressureUnit:"hPa",min:"Мин.",max:"Макс.",
  prob:"Вероятност за валежи",clear:"Ясно",mainlyClear:"Предимно ясно",partlyCloudy:"Променлива облачност",
  overcast:"Облачно",fog:"Мъгла",drizzle:"Ръмеж",freezingDrizzle:"Леден ръмеж",rain:"Дъжд",
  freezingRain:"Леден дъжд",snow:"Сняг",snowGrains:"Снежни зърна",snowShowers:"Снеговалежи",
  thunderstorm:"Гръмотевична буря",unknown:"Изберете команда от клавиатурата.",
  horoscopeIntro:"Хороскоп за днес",love:"Любов",work:"Работа",health:"Енергия",
  loveText:"В отношенията заложете на искреност и внимание. Малък жест може да подобри деня.",
  workText:"Подредете задачите си и се съсредоточете върху най-важното. Не прибързвайте с решенията.",
  healthText:"Пазете баланса между активност и почивка. Дайте си време за възстановяване.",
  pressureHigh:"Високо налягане – обикновено по-устойчиво време.",pressureLow:"Ниско налягане – възможно е по-неустойчиво време.",
  pressureNormal:"Средно атмосферно налягане.",pressureNote:"Стойността е налягане, коригирано към морското равнище.",
  alarmMenu:"Настройки на алармата",alarmSet:"➕ Настрой час",alarmDisable:"🔕 Изключи аларма за ден",
  alarmStatus:"📋 Моите аларми",chooseDay:"Изберете ден от седмицата:",
  enterTime:"Въведете час във формат ЧЧ:ММ (например 07:30).",alarmSaved:"Алармата е запазена.",
  alarmDisabled:"Алармата за избрания ден е изключена.",noAlarms:"Нямате настроени аларми.",
  alarmList:"Вашите седмични аларми:",alarmSent:"Добро утро! Ето вашата прогноза:",
  dailyForecast:"🌅 Автоматична сутрешна прогноза",back:"⬅️ Назад",
  invalidTime:"Невалиден час. Използвайте формат ЧЧ:ММ, например 07:30.",
  mon:"Понеделник",tue:"Вторник",wed:"Сряда",thu:"Четвъртък",fri:"Петък",sat:"Събота",sun:"Неделя"
};
const DAYS=["mon","tue","wed","thu","fri","sat","sun"];
const SIGNS=["Овен","Телец","Близнаци","Рак","Лъв","Дева","Везни","Скорпион","Стрелец","Козирог","Водолей","Риби"];
const GLYPHS=["♈","♉","♊","♋","♌","♍","♎","♏","♐","♑","♒","♓"];
const ENGLISH_FALLBACK={
  welcome:"Welcome to METEO BULGARIA / WORLD WEATHER! Choose an option. Created with love by Georgi Zahariev – Bulgaria 🇧🇬",
  today:"🌤️ Weather today",tomorrow:"📅 Weather tomorrow",week:"📆 7-day forecast",barometer:"🌡️ Barometer",
  horoscope:"♈ Horoscope",language:"🌐 Language",alarm:"⏰ Alarm",location:"📍 Share location",
  askLocation:"Share your location using the button below.",chooseLanguage:"Choose a language:",saved:"Language changed.",
  chooseSign:"Choose your zodiac sign:",todayTitle:"Today",tomorrowTitle:"Tomorrow",weekTitle:"7-day forecast",
  barometerTitle:"Barometer – atmospheric pressure",feels:"Feels like",humidity:"Humidity",wind:"Wind",
  precip:"Precipitation",pressure:"Atmospheric pressure",pressureUnit:"hPa",min:"Min.",max:"Max.",
  prob:"Precipitation probability",clear:"Clear",mainlyClear:"Mainly clear",partlyCloudy:"Partly cloudy",
  overcast:"Cloudy",fog:"Fog",drizzle:"Drizzle",freezingDrizzle:"Freezing drizzle",rain:"Rain",
  freezingRain:"Freezing rain",snow:"Snow",snowGrains:"Snow grains",snowShowers:"Snow showers",
  thunderstorm:"Thunderstorm",unknown:"Choose a command from the keyboard.",
  horoscopeIntro:"Today's horoscope",love:"Love",work:"Work",health:"Energy",
  loveText:"Choose honesty and care in relationships. A small gesture can improve the day.",
  workText:"Organize your tasks and focus on what matters most. Do not rush decisions.",
  healthText:"Balance activity and rest. Give yourself time to recover.",
  pressureHigh:"High pressure – generally more stable weather.",pressureLow:"Low pressure – more unsettled weather may occur.",
  pressureNormal:"Average atmospheric pressure.",pressureNote:"This is pressure adjusted to sea level.",
  alarmMenu:"Alarm settings",alarmSet:"➕ Set time",alarmDisable:"🔕 Disable alarm for a day",
  alarmStatus:"📋 My alarms",chooseDay:"Choose a day of the week:",enterTime:"Enter time in HH:MM format (for example 07:30).",
  alarmSaved:"Alarm saved.",alarmDisabled:"Alarm for the selected day has been disabled.",
  noAlarms:"You have no alarms set.",alarmList:"Your weekly alarms:",
  alarmSent:"Good morning! Here is your forecast:",dailyForecast:"🌅 Automatic morning forecast",
  back:"⬅️ Back",invalidTime:"Invalid time. Use HH:MM, for example 07:30.",
  mon:"Monday",tue:"Tuesday",wed:"Wednesday",thu:"Thursday",fri:"Friday",sat:"Saturday",sun:"Sunday"
};

function detectLanguage(code){
  const lower=String(code||"en").replaceAll("_","-").toLowerCase();
  if(ALIASES[lower]) return ALIASES[lower];
  const base=lower.split("-")[0];
  return LANGS[base]?base:"en";
}
function targetLanguage(lang){
  if(lang==="zh") return "zh-CN";
  if(lang==="zh-TW") return "zh-TW";
  if(lang==="fil") return "tl";
  return lang;
}
async function fetchWithTimeout(url,ms=6500){
  const controller=new AbortController(),timer=setTimeout(()=>controller.abort(),ms);
  try{return await fetch(url,{signal:controller.signal});}
  finally{clearTimeout(timer);}
}
async function googleTranslate(lang,source){
  const url=new URL("https://translate.googleapis.com/translate_a/single");
  url.search=new URLSearchParams({client:"gtx",sl:"bg",tl:targetLanguage(lang),dt:"t",q:source});
  const response=await fetchWithTimeout(url);
  if(!response.ok) throw new Error(`Google translation HTTP ${response.status}`);
  const data=await response.json();
  const result=Array.isArray(data?.[0])?data[0].map(x=>x?.[0]||"").join(""):"";
  if(!result||result===source) throw new Error("Google returned no translated text");
  return result;
}
async function myMemoryTranslate(lang,source){
  const url=new URL("https://api.mymemory.translated.net/get");
  url.search=new URLSearchParams({q:source,langpair:`bg|${targetLanguage(lang)}`,mt:"1"});
  const response=await fetchWithTimeout(url);
  if(!response.ok) throw new Error(`MyMemory translation HTTP ${response.status}`);
  const data=await response.json(),result=String(data?.responseData?.translatedText||"").trim();
  if(!result||Number(data?.responseStatus)!==200||/MYMEMORY WARNING|QUOTA|PLEASE CONTACT/i.test(result)||result.toLowerCase()===source.toLowerCase())
    throw new Error(data?.responseDetails||"MyMemory returned no translated text");
  return result;
}
async function translate(env,lang,key,source){
  if(lang==="bg") return source;
  const cacheKey=`tr:v8:${lang}:${key}`;
  try{const cached=await env.BOT_DATA.get(cacheKey);if(cached)return cached;}catch(e){console.error("KV read failed",e);}
  for(const provider of [googleTranslate,myMemoryTranslate]){
    try{
      const result=await provider(lang,source);
      if(result){try{await env.BOT_DATA.put(cacheKey,result,{expirationTtl:15552000});}catch(e){console.error("KV cache write failed",e);}return result;}
    }catch(e){console.error(`Translation provider ${provider.name} failed`,lang,key,e);}
  }
  return ENGLISH_FALLBACK[key]||source;
}
async function texts(env,lang){
  const out={},entries=Object.entries(T);let cursor=0;
  async function worker(){while(cursor<entries.length){const i=cursor++,[key,value]=entries[i];out[key]=await translate(env,lang,key,value);}}
  await Promise.all(Array.from({length:3},worker));return out;
}
async function telegram(env,method,data){
  const response=await fetch(`${TG}/bot${env.BOT_TOKEN}/${method}`,{
    method:"POST",headers:{"content-type":"application/json"},body:JSON.stringify(data)
  });
  const result=await response.json();if(!result.ok)console.error("Telegram API",method,result);return result;
}
async function send(env,chatId,message,reply_markup){
  return telegram(env,"sendMessage",{chat_id:chatId,text:message,reply_markup,disable_web_page_preview:true});
}
function mainKeyboard(t){
  return {keyboard:[[{text:t.today},{text:t.tomorrow}],[{text:t.week},{text:t.barometer}],
    [{text:t.horoscope},{text:t.language}],[{text:t.alarm}]],
    resize_keyboard:true,one_time_keyboard:false,is_persistent:true};
}
async function getUser(env,id,languageCode){
  const user=await env.BOT_DATA.get(`user:${id}`,"json")||{};
  if(!user.langManual) user.lang=detectLanguage(languageCode);
  if(!user.lang) user.lang="en";
  await env.BOT_DATA.put(`user:${id}`,JSON.stringify(user));return user;
}
async function requestLocation(env,chatId,user,kind){
  const t=await texts(env,user.lang);
  await env.BOT_DATA.put(`pending:${chatId}`,kind,{expirationTtl:900});
  const keyboard=[[{text:t.location,request_location:true}],[{text:t.today},{text:t.tomorrow}],
    [{text:t.week},{text:t.barometer}],[{text:t.horoscope},{text:t.language}],[{text:t.alarm}]];
  return send(env,chatId,t.askLocation,{keyboard,resize_keyboard:true,one_time_keyboard:false,is_persistent:true});
}
function weatherKey(code){
  if(code===0)return"clear";if(code===1)return"mainlyClear";if(code===2)return"partlyCloudy";if(code===3)return"overcast";
  if([45,48].includes(code))return"fog";if([51,53,55].includes(code))return"drizzle";
  if([56,57].includes(code))return"freezingDrizzle";if([61,63,65,80,81,82].includes(code))return"rain";
  if([66,67].includes(code))return"freezingRain";if([71,73,75].includes(code))return"snow";
  if(code===77)return"snowGrains";if([85,86].includes(code))return"snowShowers";
  if([95,96,99].includes(code))return"thunderstorm";return"overcast";
}
const WEATHER_ICONS={clear:"☀️",mainlyClear:"🌤️",partlyCloudy:"⛅",overcast:"☁️",fog:"🌫️",drizzle:"🌦️",
  freezingDrizzle:"🌧️",rain:"🌧️",freezingRain:"🌧️",snow:"❄️",snowGrains:"🌨️",snowShowers:"🌨️",thunderstorm:"⛈️"};
async function condition(env,lang,code){const key=weatherKey(code);return `${WEATHER_ICONS[key]} ${await translate(env,lang,key,T[key])}`;}
function formatDate(date,lang){
  const locale=lang==="zh"?"zh-CN":lang==="zh-TW"?"zh-TW":lang;
  try{return new Intl.DateTimeFormat(locale,{weekday:"long",day:"numeric",month:"long",timeZone:"UTC"}).format(new Date(`${date}T12:00:00Z`));}
  catch{return date;}
}
async function fetchWeather(user,days=2){
  const url=new URL("https://api.open-meteo.com/v1/forecast");
  url.search=new URLSearchParams({latitude:user.lat,longitude:user.lon,
    current:"temperature_2m,relative_humidity_2m,apparent_temperature,precipitation,weather_code,wind_speed_10m,pressure_msl",
    daily:"weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max",
    forecast_days:String(days),timezone:"auto"});
  const response=await fetch(url);if(!response.ok)throw new Error(`Weather API HTTP ${response.status}`);return response.json();
}
async function reversePlace(lat,lon){
  try{
    const url=new URL("https://geocoding-api.open-meteo.com/v1/reverse");
    url.search=new URLSearchParams({latitude:String(lat),longitude:String(lon),language:"en",format:"json"});
    const r=await fetchWithTimeout(url,5000);if(!r.ok)return"";
    const x=(await r.json())?.results?.[0];return x?[x.name,x.admin1,x.country].filter(Boolean).join(", "):"";
  }catch{return"";}
}
async function forecast(env,chatId,user,kind){
  if(typeof user.lat!=="number"||typeof user.lon!=="number")return requestLocation(env,chatId,user,kind);
  const t=await texts(env,user.lang),data=await fetchWeather(user,kind==="week"?7:2);
  if(data.timezone)user.timezone=data.timezone;
  const place=user.place||`${user.lat.toFixed(2)}, ${user.lon.toFixed(2)}`;
  let message=`🌍 ${place}\n`;
  if(kind==="today"){
    const c=data.current;
    message+=`${t.todayTitle}\n${await condition(env,user.lang,c.weather_code)}\n🌡️ ${Math.round(c.temperature_2m)}°C (${t.feels}: ${Math.round(c.apparent_temperature)}°C)\n💧 ${t.humidity}: ${c.relative_humidity_2m}%\n💨 ${t.wind}: ${Math.round(c.wind_speed_10m)} km/h\n🌧️ ${t.precip}: ${c.precipitation} mm\n🧭 ${t.pressure}: ${Math.round(c.pressure_msl)} ${t.pressureUnit}`;
  }else{
    message+=kind==="tomorrow"?t.tomorrowTitle:t.weekTitle;
    const start=kind==="tomorrow"?1:0,end=kind==="tomorrow"?2:7;
    for(let i=start;i<Math.min(end,data.daily.time.length);i++)
      message+=`\n\n${formatDate(data.daily.time[i],user.lang)} · ${await condition(env,user.lang,data.daily.weather_code[i])}\n🌡️ ${t.min} ${Math.round(data.daily.temperature_2m_min[i])}°C / ${t.max} ${Math.round(data.daily.temperature_2m_max[i])}°C\n🌧️ ${t.prob}: ${data.daily.precipitation_probability_max[i]??"—"}%`;
  }
  await env.BOT_DATA.put(`user:${chatId}`,JSON.stringify(user));return send(env,chatId,message,mainKeyboard(t));
}
async function showBarometer(env,chatId,user){
  if(typeof user.lat!=="number"||typeof user.lon!=="number")return requestLocation(env,chatId,user,"barometer");
  const t=await texts(env,user.lang),data=await fetchWeather(user,1),pressure=Math.round(data.current.pressure_msl);
  if(data.timezone)user.timezone=data.timezone;
  let interpretation=t.pressureNormal;if(pressure>=1020)interpretation=t.pressureHigh;else if(pressure<=1000)interpretation=t.pressureLow;
  const place=user.place||`${user.lat.toFixed(2)}, ${user.lon.toFixed(2)}`;
  await env.BOT_DATA.put(`user:${chatId}`,JSON.stringify(user));
  return send(env,chatId,`🌍 ${place}\n${t.barometerTitle}\n\n🧭 ${t.pressure}: ${pressure} ${t.pressureUnit}\n${interpretation}\n\n${t.pressureNote}`,mainKeyboard(t));
}
async function languageMenu(env,chatId,user){
  const t=await texts(env,user.lang),entries=Object.entries(LANGS),rows=[];
  for(let i=0;i<entries.length;i+=2)rows.push(entries.slice(i,i+2).map(([code,name])=>({text:`${code} | ${name}`})));
  rows.push([{text:t.today},{text:t.horoscope}],[{text:t.alarm}]);
  return send(env,chatId,t.chooseLanguage,{keyboard:rows,resize_keyboard:true,one_time_keyboard:false,is_persistent:true});
}
async function horoscopeMenu(env,chatId,user){
  const t=await texts(env,user.lang),rows=[];
  for(let i=0;i<12;i+=2)rows.push([
    {text:`${GLYPHS[i]} ${await translate(env,user.lang,`sign${i}`,SIGNS[i])}`},
    {text:`${GLYPHS[i+1]} ${await translate(env,user.lang,`sign${i+1}`,SIGNS[i+1])}`}]);
  rows.push([{text:t.today},{text:t.barometer}],[{text:t.language},{text:t.alarm}]);
  return send(env,chatId,t.chooseSign,{keyboard:rows,resize_keyboard:true,one_time_keyboard:false,is_persistent:true});
}
async function horoscope(env,chatId,user,index){
  const t=await texts(env,user.lang),sign=await translate(env,user.lang,`sign${index}`,SIGNS[index]);
  const love=await translate(env,user.lang,`love:${index}`,T.loveText);
  const work=await translate(env,user.lang,`work:${index}`,T.workText);
  const health=await translate(env,user.lang,`health:${index}`,T.healthText);
  return send(env,chatId,`${GLYPHS[index]} ${sign}\n${t.horoscopeIntro}\n\n❤️ ${t.love}: ${love}\n💼 ${t.work}: ${work}\n🌿 ${t.health}: ${health}`,mainKeyboard(t));
}
function dayKeyboard(t){
  return {keyboard:[[{text:t.mon},{text:t.tue}],[{text:t.wed},{text:t.thu}],[{text:t.fri},{text:t.sat}],
    [{text:t.sun}],[{text:t.back}]],resize_keyboard:true,one_time_keyboard:false,is_persistent:true};
}
async function alarmMenu(env,chatId,user){
  const t=await texts(env,user.lang);
  return send(env,chatId,t.alarmMenu,{keyboard:[[{text:t.alarmSet},{text:t.alarmStatus}],[{text:t.alarmDisable}],[{text:t.back}]],
    resize_keyboard:true,one_time_keyboard:false,is_persistent:true});
}
async function alarmMenuMarkup(t){
  return {keyboard:[[{text:t.alarmSet},{text:t.alarmStatus}],[{text:t.alarmDisable}],[{text:t.back}]],
    resize_keyboard:true,one_time_keyboard:false,is_persistent:true};
}
async function alarmStatus(env,chatId,user){
  const t=await texts(env,user.lang),a=user.alarms||{};
  const lines=await Promise.all(DAYS.filter(d=>a[d]).map(async d=>`${await translate(env,user.lang,d,T[d])}: ${a[d]}`));
  return send(env,chatId,lines.length?`${t.alarmList}\n${lines.join("\n")}`:t.noAlarms,await alarmMenuMarkup(t));
}
async function handleTelegram(request,env){
  const update=await request.json(),m=update.message;if(!m?.chat?.id)return new Response("ok");
  const chatId=m.chat.id,from=m.from||{},userId=from.id||chatId,user=await getUser(env,userId,from.language_code);
  const t=await texts(env,user.lang),value=String(m.text||"").trim();
  if(m.location){
    user.lat=m.location.latitude;user.lon=m.location.longitude;
    user.place=await reversePlace(user.lat,user.lon)||`${user.lat.toFixed(2)}, ${user.lon.toFixed(2)}`;
    await env.BOT_DATA.put(`user:${userId}`,JSON.stringify(user));
    const pending=await env.BOT_DATA.get(`pending:${chatId}`)||"today";
    await env.BOT_DATA.delete(`pending:${chatId}`);
    if(pending==="barometer")await showBarometer(env,chatId,user);else await forecast(env,chatId,user,pending);
    return new Response("ok");
  }
  if(value.startsWith("/start")||value.startsWith("/keyboard")){
    const welcomeKey=`welcomed:${userId}`,first=!(await env.BOT_DATA.get(welcomeKey));
    await send(env,chatId,first?t.welcome:t.unknown,mainKeyboard(t));
    if(first)await env.BOT_DATA.put(welcomeKey,"1");return new Response("ok");
  }
  const pending=await env.BOT_DATA.get(`flow:${userId}`);
  if(value===t.back||value==="⬅️ Назад"||value==="⬅️ Back"){
    await env.BOT_DATA.delete(`flow:${userId}`);
    if(pending)await alarmMenu(env,chatId,user);
    else await send(env,chatId,t.unknown,mainKeyboard(t));
    return new Response("ok");
  }
  if(pending==="alarm-set-day"||pending==="alarm-disable-day"){
    const day=DAYS.find(d=>value===t[d]||value===T[d]);
    if(day){
      if(pending==="alarm-set-day"){
        await env.BOT_DATA.put(`flow:${userId}`,`alarm-time:${day}`,{expirationTtl:600});
        await send(env,chatId,t.enterTime,mainKeyboard(t));return new Response("ok");
      }
      user.alarms=user.alarms||{};delete user.alarms[day];
      await env.BOT_DATA.put(`user:${userId}`,JSON.stringify(user));await env.BOT_DATA.delete(`flow:${userId}`);
      await send(env,chatId,t.alarmDisabled,await alarmMenuMarkup(t));return new Response("ok");
    }
  }
  if(pending?.startsWith("alarm-time:")){
    const day=pending.split(":")[1],match=value.match(/^(\d{1,2}):(\d{2})$/);
    if(!match||Number(match[1])>23||Number(match[2])>59){await send(env,chatId,t.invalidTime,mainKeyboard(t));return new Response("ok");}
    user.alarms=user.alarms||{};user.alarms[day]=`${String(Number(match[1])).padStart(2,"0")}:${match[2]}`;
    await env.BOT_DATA.put(`user:${userId}`,JSON.stringify(user));await env.BOT_DATA.delete(`flow:${userId}`);
    await send(env,chatId,t.alarmSaved,await alarmMenuMarkup(t));return new Response("ok");
  }
  const actions=[[t.today,"today"],[t.tomorrow,"tomorrow"],[t.week,"week"],[t.barometer,"barometer"],
    ["🌤️ Времето днес","today"],["📅 Времето утре","tomorrow"],["📆 Прогноза за 7 дни","week"],["🌡️ Барометър","barometer"]];
  const action=actions.find(([label])=>label===value);
  if(action){
    if(action[1]==="barometer")await showBarometer(env,chatId,user);else await forecast(env,chatId,user,action[1]);
    return new Response("ok");
  }
  if(value===t.language||value==="🌐 Език"){await languageMenu(env,chatId,user);return new Response("ok");}
  if(value===t.horoscope||value==="♈ Хороскоп"){await horoscopeMenu(env,chatId,user);return new Response("ok");}
  if(value===t.alarm||value==="⏰ Аларма"){await alarmMenu(env,chatId,user);return new Response("ok");}
  if(value===t.alarmSet){await env.BOT_DATA.put(`flow:${userId}`,"alarm-set-day",{expirationTtl:600});await send(env,chatId,t.chooseDay,dayKeyboard(t));return new Response("ok");}
  if(value===t.alarmDisable){await env.BOT_DATA.put(`flow:${userId}`,"alarm-disable-day",{expirationTtl:600});await send(env,chatId,t.chooseDay,dayKeyboard(t));return new Response("ok");}
  if(value===t.alarmStatus){await alarmStatus(env,chatId,user);return new Response("ok");}
  const langMatch=value.match(/^([a-z]{2}(?:-[A-Z]{2})?)\s\|\s/);
  if(langMatch&&Object.prototype.hasOwnProperty.call(LANGS,langMatch[1])){
    user.lang=langMatch[1];user.langManual=true;
    await env.BOT_DATA.put(`user:${userId}`,JSON.stringify(user));
    const nt=await texts(env,user.lang);await send(env,chatId,nt.saved,mainKeyboard(nt));return new Response("ok");
  }
  for(let i=0;i<12;i++){
    const sign=await translate(env,user.lang,`sign${i}`,SIGNS[i]);
    if(value===`${GLYPHS[i]} ${sign}`||value===`${GLYPHS[i]} ${SIGNS[i]}`){await horoscope(env,chatId,user,i);return new Response("ok");}
  }
  await send(env,chatId,t.unknown,mainKeyboard(t));return new Response("ok");
}
function localParts(date,timezone){
  const parts=new Intl.DateTimeFormat("en-GB",{timeZone:timezone,year:"numeric",month:"2-digit",day:"2-digit",
    hour:"2-digit",minute:"2-digit",hourCycle:"h23",weekday:"short"}).formatToParts(date);
  const out={};for(const p of parts)out[p.type]=p.value;return out;
}
async function sendMorningForecast(env,chatId,user,prefix=""){
  const t=await texts(env,user.lang);if(typeof user.lat!=="number"||typeof user.lon!=="number")return;
  const data=await fetchWeather(user,1),c=data.current,place=user.place||"";
  const message=`${prefix?prefix+"\n":""}${t.dailyForecast}\n🌍 ${place}\n${t.todayTitle}\n${await condition(env,user.lang,c.weather_code)}\n🌡️ ${Math.round(c.temperature_2m)}°C (${t.feels}: ${Math.round(c.apparent_temperature)}°C)\n💧 ${t.humidity}: ${c.relative_humidity_2m}%\n💨 ${t.wind}: ${Math.round(c.wind_speed_10m)} km/h\n🌧️ ${t.precip}: ${c.precipitation} mm\n🧭 ${t.pressure}: ${Math.round(c.pressure_msl)} ${t.pressureUnit}`;
  await send(env,chatId,message,mainKeyboard(t));
}
async function scheduled(env){
  let cursor;
  do{
    const page=await env.BOT_DATA.list({prefix:"user:",cursor,limit:1000});
    for(const key of page.keys){
      const id=key.name.slice(5);
      try{
        const user=await env.BOT_DATA.get(key.name,"json");
        if(!user||typeof user.lat!=="number"||typeof user.lon!=="number")continue;
        const zone=user.timezone||"Europe/Sofia",p=localParts(new Date(),zone);
        const weekday={Mon:"mon",Tue:"tue",Wed:"wed",Thu:"thu",Fri:"fri",Sat:"sat",Sun:"sun"}[p.weekday];
        if(!weekday)continue;
        const date=`${p.year}-${p.month}-${p.day}`;
        if(p.hour==="07"&&p.minute==="00"){
          const marker=`sent:forecast:${id}:${date}`;
          if(!(await env.BOT_DATA.get(marker))){
            await sendMorningForecast(env,id,user);
            await env.BOT_DATA.put(marker,"1",{expirationTtl:172800});
          }
        }
        const alarm=user.alarms?.[weekday];
        if(alarm&&alarm!=="07:00"&&p.hour===alarm.slice(0,2)&&p.minute===alarm.slice(3,5)){
          const marker=`sent:alarm:${id}:${weekday}:${date}`;
          if(!(await env.BOT_DATA.get(marker))){
            const t=await texts(env,user.lang);await sendMorningForecast(env,id,user,t.alarmSent);
            await env.BOT_DATA.put(marker,"1",{expirationTtl:172800});
          }
        }
      }catch(error){console.error("Scheduled user failed",key.name,error);}
    }
    cursor=page.cursor;
  }while(cursor);
}
export default {
  async fetch(request,env){
    const url=new URL(request.url);
    if(url.pathname==="/telegram"&&request.method==="POST"){
      if(!env.BOT_TOKEN||!env.BOT_DATA)return new Response("Missing BOT_TOKEN or BOT_DATA binding",{status:500});
      try{
        await handleTelegram(request,env);
        // Telegram API helper returns JSON objects; webhook must always return a Cloudflare Response.
        return new Response("ok",{status:200,headers:{"content-type":"text/plain; charset=utf-8"}});
      }catch(error){
        console.error("Meteo Bulgaria Telegram update failed",error);
        // Acknowledge the update to Telegram to prevent endless retries.
        return new Response("ok",{status:200,headers:{"content-type":"text/plain; charset=utf-8"}});
      }
    }
    if(url.pathname==="/health")return new Response("Meteo Bulgaria Telegram Worker OK");
    return new Response("Not found",{status:404});
  },
  async scheduled(controller,env,ctx){ctx.waitUntil(scheduled(env));}
};
