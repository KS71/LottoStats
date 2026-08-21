import openpyxl

wb = openpyxl.load_workbook('Lotto.xlsx')
ws = wb['Data']

month_map = {'Januar':1,'Februar':2,'Marts':3,'April':4,'Maj':5,'Juni':6,'Juli':7}

lines = []
for row in range(5, ws.max_row + 1):
    dato = ws.cell(row=row, column=3).value
    kl = ws.cell(row=row, column=4).value
    maaned = ws.cell(row=row, column=5).value
    spil = ws.cell(row=row, column=6).value
    kobt = ws.cell(row=row, column=7).value
    vundet_raw = ws.cell(row=row, column=8).value
    klub = ws.cell(row=row, column=9).value
    if dato is None:
        continue

    day = int(dato)
    month = month_map[maaned]
    year = 2026

    # Parse time
    if kl:
        hour = kl.hour
        minute = kl.minute
    else:
        hour = 0
        minute = 0

    # Parse won
    if vundet_raw is None:
        won_str = 'null'
    elif isinstance(vundet_raw, str):
        won_str = vundet_raw.replace(',', '.')
    else:
        won_str = str(float(vundet_raw))

    # Fix klub encoding
    if klub:
        klub_fixed = klub.replace('\ufffd', 'Å')
    else:
        klub_fixed = klub

    lines.append(f'            p({year},{month},{day},{hour},{minute}, "{spil}", {kobt}, {won_str}, "{klub_fixed}")')

print("// Generated from Lotto.xlsx Data tab")
print(f"// {len(lines)} purchases, year 2026")
for line in lines:
    print(line + ",")
