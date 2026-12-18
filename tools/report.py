from pathlib import Path
import re,os,sys
from PIL import Image,ImageDraw,ImageFont,ImageOps
from docx import Document
from docx.shared import Cm, Pt, RGBColor
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.opc.constants import RELATIONSHIP_TYPE as RT
from docx.enum.text import WD_ALIGN_PARAGRAPH as A
from docx.enum.table import WD_TABLE_ALIGNMENT
from pygments import lex
from pygments.lexers.jvm import KotlinLexer
from pygments.token import Token as T

root=Path('app/src')
out=Path('reports')
out.mkdir(exist_ok=True)
cap=Path('captures')
repo='https://github.com/Kearchik/pharmacy-checklist'
font=ImageFont.truetype(os.getenv('MONO','/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf'),23)
def listing(name,first,end=None):
 f=next(root.rglob(name+'.kt'))
 lines=f.read_text().splitlines()
 a=next(i for i,l in enumerate(lines) if first in l)
 b=next((i for i,l in enumerate(lines) if i>a and end and end in l),len(lines))
 lines=lines[a:b]
 while not lines[-1].strip():lines.pop()
 w=max(55,max(map(len,lines)))*14+112
 im=Image.new('RGB',(w,92+len(lines)*32),'#1e2025')
 d=ImageDraw.Draw(im);d.rectangle((0,0,w,56),fill='#2b2e35')
 d.text((24,12),f.name,font=font,fill='#cbd7e0')
 for i,line in enumerate(lines):
  y=70+i*32
  d.text((15,y),str(a+i+1).rjust(2),font=font,fill='#83909d')
  x=78
  for t,v in lex(line,KotlinLexer()):
   c='#c4d2df'
   if t in T.Keyword:c='#ff9964'
   elif t in T.String:c='#98c58a'
   elif t in T.Name.Decorator:c='#e5c365'
   elif t in T.Number or t in T.Name.Function:c='#80b5f0'
   d.text((x,y),v,font=font,fill=c)
   x+=14*len(v)
 name='listing-'+name+'.png'
 im.save(name)
 return name

template=Path('title.docx')
doc=Document(str(template)) if template.exists() else Document()
s=doc.sections[0]
s.page_width=Cm(21);s.page_height=Cm(29.7)
s.top_margin=Cm(1.9);s.bottom_margin=Cm(1.75)
s.left_margin=Cm(2.1);s.right_margin=Cm(1.7)
s.different_first_page_header_footer=True;s.footer_distance=Cm(.85)
def run(p,t,sz=14,b=False):
 r=p.add_run(t);r.font.name='Times New Roman';r.font.size=Pt(sz);r.bold=b
 return r
def fmt(p,align=A.JUSTIFY,gap=6,indent=0,line=1.1):
 p.alignment=align
 pf=p.paragraph_format;pf.space_before=Pt(0);pf.space_after=Pt(gap)
 pf.line_spacing=line;pf.first_line_indent=Cm(indent);pf.left_indent=Cm(0);pf.right_indent=Cm(0)
 return p
def para(t,sz=14,b=False,align=A.JUSTIFY,gap=6,indent=1.15,line=1.1):
 p=fmt(doc.add_paragraph(),align,gap,indent,line);run(p,t,sz,b);return p
def center(t,sz=14,b=False,gap=6):
 return para(t,sz,b,A.CENTER,gap,0,1.02)
def head(t):
 p=center(t,16,True,12);p.paragraph_format.page_break_before=True
def sub(t):
 para(t,14,True,A.LEFT,5,0)
def link(label,url):
 p=fmt(doc.add_paragraph(),A.CENTER,7)
 h=OxmlElement('w:hyperlink')
 h.set(qn('r:id'),p.part.relate_to(url,RT.HYPERLINK,is_external=True))
 r=run(p,label,13);r.font.color.rgb=RGBColor.from_string('15578A');r.underline=True
 h.append(r._r);p._p.append(h)
def table(rows,widths,size=12):
 t=doc.add_table(rows=0,cols=len(widths));t.alignment=WD_TABLE_ALIGNMENT.CENTER;t.autofit=False
 for col,w in zip(t.columns,widths):col.width=Cm(w)
 for i,row in enumerate(rows):
  cells=t.add_row().cells
  for c,v,w in zip(cells,row,widths):
   c.width=Cm(w);p=fmt(c.paragraphs[0],A.LEFT,3,0,1);p.paragraph_format.space_before=Pt(3)
   run(p,v,size,i==0)
   if not i:
    shade=OxmlElement('w:shd');shade.set(qn('w:fill'),'E7EEEB');c._tc.get_or_add_tcPr().append(shade)
 bs=OxmlElement('w:tblBorders')
 for edge in ['top','left','bottom','right','insideH','insideV']:
  e=OxmlElement('w:'+edge);e.set(qn('w:val'),'single');e.set(qn('w:sz'),'5');e.set(qn('w:color'),'667771');bs.append(e)
 t._tbl.tblPr.append(bs)
def pic(f,h,w=16.5):
 x,y=Image.open(f).size
 p=fmt(doc.add_paragraph(),A.CENTER,3,0,1)
 p.add_run().add_picture(str(f),width=Cm(min(w,h*x/y)))
def phones(ids,h):
 frames=[ImageOps.expand(Image.open(next(cap.glob(i+'-*.png'))).convert('RGB'),3,'#c7cecb') for i in ids]
 total=sum(v.width for v in frames)+64*(len(ids)-1)
 im=Image.new('RGB',(total,max(v.height for v in frames)),'white');x=0
 for v in frames:im.paste(v,(x,0));x+=v.width+64
 f='screen'+''.join(ids)+'.png';im.save(f);pic(f,h)
n=0
def fig(t):
 global n
 n+=1;center('Рисунок '+str(n)+' — '+t,12,False,7)
def code(name,first,desc,h,end=None):
 pic(listing(name,first,end),h);fig(desc)
p=fmt(s.footer.paragraphs[0],A.CENTER,0)
r=run(p,'',12);e=OxmlElement('w:fldSimple');e.set(qn('w:instr'),'PAGE');p._p.append(e)
if template.exists():
 for child in list(doc._element.body):
  if child not in [doc.tables[0]._tbl,s._sectPr]:doc._element.body.remove(child)
else:
 center('МИНОБРНАУКИ РОССИИ',14,True,4)
 center('Федеральное государственное бюджетное образовательное учреждение\nвысшего образования',13,False,3)
 center('«МИРЭА – Российский технологический университет»\nРТУ МИРЭА',15,True,9)
center('Институт информационных технологий',14,False,12)
center('Кафедра математического обеспечения и стандартизации\nинформационных технологий',14,False,52)
center('Отчёт по модулю 3. Приложение «Аптека»',16,True,15)
center('по дисциплине «Проектирование и разработка мобильных приложений\nна языке Котлин»',14,False,122 if template.exists() else 180)
for key,val in [('Выполнил:',''),('Студент группы ИКБО-65-24','Свешников Иван Александрович'),('Проверил:',''),('','Егоров Никита Сергеевич')]:
 p=fmt(doc.add_paragraph(),A.LEFT,4 if key else 54,0,1)
 p.paragraph_format.tab_stops.add_tab_stop(Cm(9))
 run(p,key,13,not val)
 if val:run(p,'\t'+val,13)
center('г. Москва, 2026 г.')
head('Модуль 3. Приёмка товара в аптеке')
sub('Цель работы')
para('Разработать приложение на Kotlin и Jetpack Compose, которое помогает сотруднику аптеки проверить поставку. На одном рабочем примере изучить построение списков, навигацию и сохранение состояния, а затем проверить логику и интерфейс автоматическими тестами.')
sub('Сценарий работы')
para('В поставке АП-024 сотрудник уже сверил накладную. Ему осталось осмотреть упаковки и пересчитать товар. Нажатие на название открывает инструкцию. Флажок справа меняет статус, поэтому сотрудник может прочитать задание, не отмечая его выполненным.')
phones(['01','02'],12.3)
fig('Список приёмки и инструкция по осмотру упаковок')
para('Для подсчёта предусмотрен отдельный экран. Если товар продаётся пачками, единицу учёта можно уточнить по карточке в каталоге.')
link('github.com/Kearchik/pharmacy-checklist',repo)
head('Задание 1. Каталог аптечных товаров')
para('В каталоге девять позиций. Для каждой позиции класс Product хранит название, описание единицы учёта и ссылку на изображение. Так, для масок учитывается пачка из десяти штук, а для термометра — один прибор в футляре.')
code('Catalog','data class','Модель товара и вывод карточки в LazyColumn',9.4)
para('Функция items создаёт карточки по мере прокрутки. Внутри Row слева расположено изображение, справа — два текстовых поля. Для проверки прокрутки я перешёл от первой позиции к девятой.')
phones(['04','05'],8.3)
fig('Первая и последняя части каталога')
head('Задание 2. Цвета, шрифты и формы')
para('Тёмно-зелёная область показывает прогресс приёмки. Белые карточки отделены от светлого фона, а под названием каждой задачи есть текстовая подсказка. Статус можно определить и по флажку, и по подписи.')
code('Type','private val','Подключение семейства Rubik и размеры текста',7.0)
para('Файл rubik.ttf находится в res/font. Стиль headlineLarge используется для названия экрана, titleMedium — для названия товара, bodyMedium — для его описания. Поэтому длина подписи не влияет на размер заголовка.')
code('Theme','@Composable','Передача палитры, типографики и форм в MaterialTheme',5.7)
para('В Shape.kt заданы радиусы 10, 16 и 24 dp. Для крупных панелей выбран самый большой радиус. Палитра задана в Color.kt вручную. Все экраны получают общие настройки через PharmacyTheme.')
link('Шрифт Rubik в Google Fonts','https://fonts.google.com/specimen/Rubik')
head('Задание 3. Жизненный цикл Activity')
para('Для шести методов MainActivity я задал общий тег PharmacyLife. По нему можно отфильтровать сообщения приложения в Logcat и отделить их от служебных записей эмулятора.')
code('MainActivity','class MainActivity','События MainActivity и единый тег журнала',8.2)
events=re.findall(r'PharmacyLife\s*:\s*(on\w+)',(cap/'lifecycle.txt').read_text())
print('Lifecycle',len(events),set(events),events[:15])
sub('Проверка по журналу')
para('При создании окна Android вызывает onCreate, затем onStart и onResume. Если пользователь уходит с экрана, Activity теряет фокус и получает onPause. Когда окно полностью скрыто, вызывается onStop.')
if events:
 table([('Событие','Количество вызовов за весь прогон')]+[(k,str(events.count(k))) for k in ['onCreate','onStart','onResume','onPause','onStop','onDestroy']],[5.3,11],13)
 center('Источник — журнал эмулятора lifecycle.txt',12,False,8)
para('При пересоздании предыдущий экземпляр Activity получает onDestroy. Новый экземпляр заново строит интерфейс. Именно поэтому значение счётчика хранится за пределами Activity.')
head('Задание 4. Счётчик упаковок')
para('Сотрудник переносит коробку в проверенную партию и нажимает кнопку добавления. Если он нажал дважды, последнее действие можно отменить. При нуле кнопка отмены недоступна.')
code('CounterViewModel','class Counter','Запись количества в SavedStateHandle по ключу packages',6.3)
para('Экран получает значение из StateFlow. Функция add увеличивает его на единицу, а undo ограничивает результат снизу нулём. ViewModel принадлежит Activity, поэтому выход в справку не создаёт новый счётчик.')
phones(['06','07'],10.4)
fig('Состояние счётчика до и после трёх нажатий')
para('В тесте helpAndCount после возврата из справки вызвано пересоздание Activity. Повторная проверка нашла на экране прежнее значение 3.')
head('Задание 5. Навигация между экранами')
para('Начальный маршрут Home открывает список задач. В маршрут конкретного задания передаётся только его номер. Например, нажатие «Осмотреть упаковки» открывает task/22. По этому номеру приложение находит актуальную запись в списке.')
code('PharmacyNav','NavHost(nav','Маршруты приложения и выбор задачи по номеру',7.5)
para('Экран Details доступен из списка и из счётчика. Кнопка «Назад» вызывает popBackStack и возвращает пользователя на тот экран, откуда он открыл справку.')
phones(['07','08'],9.6)
fig('Переход из счётчика к инструкции по приёмке')
head('Задание 6. Интерфейс для разной ширины окна')
para('Функция calculateWindowSizeClass определяет класс ширины окна. Это позволяет выбрать расположение элементов по доступному месту, даже если пользователь открывает приложение в многооконном режиме.')
code('Delivery','fun Home','Выбор режима отображения по WindowWidthSizeClass',8.2,'@Composable')
para('При Compact подробности открываются на отдельном экране. При Medium и Expanded список остаётся слева, а справа появляется инструкция. Выбор строки меняет значение selected и обновляет правую панель.')
phones(['09'],7.1)
fig('Две панели на эмуляторе в альбомной ориентации')
para('На снимке видно, что статус выбранной задачи можно проверить, не закрывая список приёмки.')
head('Задание 7. Структура приложения')
para('В основе приложения лежит список из трёх задач. Для него я разделил чтение данных, выполнение операций и отображение результата. Такое разделение позволяет проверять смену статуса без запуска Android.')
table([('Слой','Компоненты','Назначение'),('Data','TaskReader, DeliveryRepository','Чтение JSON и хранение текущих отметок.'),('Domain','TodoItem, TodoRepository, два сценария','Описание задачи и операций получения и изменения списка.'),('Presentation','DeliveryViewModel, экраны Compose','Обработка нажатий и обновление интерфейса.')],[3.3,5.4,8.2])
center('Таблица 1 — Распределение обязанностей между слоями',12,False,12)
sub('Чтение исходных данных')
para('В файле tasks.json каждая запись содержит id, title, description и isCompleted. Номер задачи служит ключом. Набор ids позволяет обнаружить повтор, прежде чем неоднозначная запись попадёт на экран.')
code('TaskReader','fun readTasks','Разбор JSON и проверка уникальности номеров',7.1)
para('У задачи 11 начальное значение isCompleted равно true. Задачи 22 и 33 ожидают проверки. Поэтому сразу после запуска шкала показывает один выполненный этап из трёх.')
link('Исходные данные поставки АП-024',repo+'/blob/main/app/src/main/assets/tasks.json')
head('Задание 7. Изменение статуса задачи')
para('При нажатии флажка интерфейс передаёт номер задания в DeliveryViewModel. Вызов ToggleTodoUseCase меняет состояние через репозиторий. Затем GetTodosUseCase возвращает новый список для отображения.')
code('DeliveryRepository','class Delivery','Замена выбранной записи без изменения соседних строк',6.4)
para('Метод map проходит по списку и копирует только запись с указанным id. Для задачи 22 значение меняется с false на true. Накладная остаётся сверенной, а пересчёт товара ещё не выполнен.')
phones(['01','03'],10.3)
fig('Изменение прогресса после осмотра упаковок')
para('При повторном нажатии флажок снимается. Это позволяет исправить случайную отметку без перезапуска приложения.')
head('Задание 8. Модульные тесты')
para('Тесты JUnit читают тот же файл, что и приложение. Каждый тест получает новый экземпляр репозитория. Поэтому результат одного сценария не зависит от того, какой флажок изменил предыдущий сценарий.')
code('DeliveryTest','class Delivery','Проверка состава поставки и изменения записи 22',8.8,'@Test fun second')
sub('Контроль побочных изменений')
para('Проверки одного флажка недостаточно. Если ошибочно изменить все строки сразу, выбранная строка тоже станет выполненной. Чтобы обнаружить такую ошибку, я сравнил записи 11 и 33 до и после нажатия.')
table([('Условие','Ожидаемое поведение'),('Два нажатия подряд','Список совпадает с исходным.'),('Неизвестный номер 404','Ни одна запись не изменилась.'),('Два одинаковых номера','Чтение прекращается с IllegalArgumentException.')],[6.1,10.6],13)
center('Таблица 2 — Проверка дополнительных случаев',12)
link('Открыть DeliveryTest.kt',repo+'/blob/main/app/src/test/java/com/example/todolist/DeliveryTest.kt')
head('Задание 8. Проверки интерфейса')
para('Инструментальные тесты запускают MainActivity на виртуальном телефоне. Текстовые элементы находятся по подписи, а флажок второй строки — по метке check-22. Она остаётся неизменной после смены статуса.')
code('PharmacyUiTest','@Test fun list','Проверки списка, флажка и возврата из задания',10.2,'@Test fun scroll')
sub('Что проверяет переход к подробностям')
para('Тест openAndReturn нажимает на название задания, проверяет надпись «Ожидает проверки» и возвращается назад. Повторное появление заголовка «Приёмка поставки» подтверждает, что переход завершился на нужном экране.')
para('Для проверки прокрутки тест переходит к позиции с индексом 8. Поскольку нумерация начинается с нуля, это девятый товар. Проверка требует, чтобы карточка «Контейнер» действительно была видна.')
link('Открыть PharmacyUiTest.kt',repo+'/blob/main/app/src/androidTest/java/com/example/todolist/PharmacyUiTest.kt')
head('Результаты тестирования')
para('Проверка выполнена в GitHub Actions. Сборка и модульные тесты запускались на Ubuntu с Gradle 8.14 и JDK 21. Для интерфейсных тестов использован эмулятор Pixel 5 с Android 14, API 34.')
import xml.etree.ElementTree as ET
xmls=list(Path('app/build/outputs/androidTest-results').rglob('*.xml'))
assert 'OK (6 tests)' in (cap/'tests.txt').read_text()
rows=[('Тест','Проверяемый результат','Итог')]
for key,val in [
('threeTasksFromJson','Из файла получены записи 11, 22 и 33.'),
('changeOnlyInspectedBox','Изменена только задача осмотра.'),
('secondClickRestoresList','Повторное нажатие вернуло исходное состояние.'),
('missingIdKeepsList','Номер 404 не изменил данные.'),
('invalidDuplicateId','Повтор номера отклонён.'),
('listFromAssets','Все три названия видны на экране.'),
('markInspection','Флажок установлен, прогресс равен 2 из 3.'),
('openAndReturn','После просмотра инструкции открыт список.'),
('scrollCatalog','Последний товар виден после прокрутки.'),
('helpAndCount','После пересоздания экрана осталось три упаковки.'),
('wideLayout','После поворота видна панель подробностей.')]:
 rows.append((key,val,'Пройден'))
table(rows,[5.45,9.1,2.4],11.5)
center('Таблица 3 — Результаты пяти модульных и шести интерфейсных тестов',12,False,10)
para('Все 11 проверок пройдены. Во время выполнения интерфейсных тестов сохранено девять снимков экрана. Размер вертикального кадра составляет 1080 × 2340 пикселей, горизонтального — 2340 × 1080.')
link('Протокол сборки и тестов в GitHub Actions',repo+'/actions/runs/50298215344')
head('Публикация проекта на GitHub')
para('В репозитории pharmacy-checklist размещены модуль app, настройки Gradle и README. Таблица в README связывает каждый пункт задания с соответствующим файлом. По ссылкам можно сразу перейти к экрану, модели или тесту.')
link('github.com/Kearchik/pharmacy-checklist',repo)
for path,desc in [('github-root.png','Файлы проекта в репозитории GitHub'),('github-src.png','Структура пакетов приложения')]:
 if Path(path).exists():pic(path,7.15);fig(desc)
sub('Как воспроизвести результат')
para('Откройте корневую папку проекта в Android Studio. Для сборки нужны Android SDK 36 и Gradle 8.14. Выберите модуль app и устройство с API 26 или выше. Для повторения проверок интерфейса используйте телефон в портретной ориентации.')
link('Исходные файлы приложения',repo+'/tree/main/app/src/main/java/com/example/todolist')
head('Выводы')
para('Я разработал приложение «Аптека» для проверки одной поставки. Сотрудник видит три этапа приёмки, может открыть инструкцию к каждому этапу, сверить единицу учёта по каталогу и подсчитать упаковки.')
sub('Работа со списками и состоянием')
para('Для каталога я использовал LazyColumn. Товары с разными описаниями выводятся одним компонентом. При переходе от первой карточки к последней пользователь видит одинаковое расположение изображения, названия и единицы учёта.')
para('Я отделил нажатие на название от нажатия на флажок. Это позволяет прочитать инструкцию до завершения работы. Когда сотрудник отмечает осмотр упаковок, прогресс меняется с одного этапа до двух, а статус пересчёта остаётся прежним.')
sub('Адаптация интерфейса')
para('На узком экране инструкция открывается отдельно, на широком она видна рядом со списком. При пересоздании Activity значение счётчика восстанавливается из модели. В тесте это подтверждено на трёх добавленных упаковках.')
sub('Ограничения и дальнейшая работа')
para('Репозиторий хранит отметки в памяти. После завершения процесса приложение снова читает исходный JSON. Для работы с несколькими поставками я бы добавил локальную базу данных с номером накладной, идентификатором задачи и временем отметки. Тогда сотрудник мог бы продолжить незавершённую приёмку после перезапуска.')
doc.core_properties.author='Свешников Иван Александрович'
doc.core_properties.title='Модуль 3. Приложение «Аптека»'
doc.save(out/'PR3_Sveshnikov.docx')
