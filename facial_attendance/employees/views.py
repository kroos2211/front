from django.shortcuts import render, redirect
from .forms import EmployeeForm
from django.utils import timezone
from django.http import JsonResponse
import numpy as np
import face_recognition
from face_recognition.api import face_distance
from .models import Employee, Attendance
from django.contrib import messages
from django.contrib.auth.decorators import login_required

def list_employees(request):
    employees = Employee.objects.all()
    return render(request, 'employees/list.html', {'employees': employees})

def add_employee(request):
    if request.method == "POST":
        form = EmployeeForm(request.POST, request.FILES)
        if form.is_valid():
            employee = form.save(commit=False)

            photo = request.FILES['photo']
            image = face_recognition.load_image_file(photo)
            encodings = face_recognition.face_encodings(image)

            if not encodings or len(encodings[0]) != 128:
                messages.error(request, "Aucun visage valide détecté dans la photo. Veuillez en choisir une autre.")
                return render(request, 'employees/add_employee.html', {'form': form})

            encoding = encodings[0].astype(np.float64)
            print("✅ Encodage extrait (taille):", encoding.shape)
            print("🔢 Premieres valeurs:", encoding[:5])
            print("📦 Taille en bytes:", len(encoding.tobytes()))

            employee.image_encoding = encoding.tobytes()
            employee.save()

            print("✅ Employé enregistré :", employee.name)
            print("📁 Encodage en base :", len(employee.image_encoding), "bytes")

            messages.success(request, "Employé ajouté avec succès !")
            return redirect('list_employees')
        else:
            messages.error(request, "Formulaire invalide.")
            return render(request, 'employees/add_employee.html', {'form': form})
    else:
        form = EmployeeForm()
        return render(request, 'employees/add_employee.html', {'form': form})

def check_in(request):
    if request.method == 'POST' and request.FILES.get('photo'):
        uploaded_file = request.FILES['photo']
        unknown_image = face_recognition.load_image_file(uploaded_file)
        unknown_encodings = face_recognition.face_encodings(unknown_image)

        if not unknown_encodings or len(unknown_encodings[0]) != 128:
            return JsonResponse({'status': 'fail', 'message': 'Aucun visage détecté.'})

        unknown_encoding = unknown_encodings[0]
        employees = Employee.objects.exclude(image_encoding__isnull=True).exclude(image_encoding__exact=b'')

        matched_employee = None
        min_dist = float('inf')
        threshold = 0.5

        for employee in employees:
            try:
                known_encoding = np.frombuffer(employee.image_encoding, dtype=np.float64)
                if known_encoding.shape != (128,):
                    continue  # ignorer les encodages corrompus

                dist = face_distance([known_encoding], unknown_encoding)[0]
                if dist < threshold and dist < min_dist:
                    min_dist = dist
                    matched_employee = employee
            except Exception as e:
                print(f"Erreur avec l'encodage de {employee.name} : {e}")

        if matched_employee:
            now = timezone.now()
            already_checked = Attendance.objects.filter(
                employee=matched_employee,
                check_in_time__date=now.date()
            ).exists()
            if already_checked:
                return JsonResponse({'status': 'fail', 'message': "Pointage déjà effectué aujourd'hui."})

            status = 'on_time' if now.hour < 9 else 'late'
            Attendance.objects.create(employee=matched_employee, status=status, check_in_time=now)
            return JsonResponse({'status': 'success', 'message': f'{matched_employee.name} pointé avec succès.', 'statut': status})

        return JsonResponse({'status': 'fail', 'message': 'Aucun employé correspondant trouvé.'})

    return JsonResponse({'status': 'fail', 'message': 'Méthode invalide ou fichier manquant.'})

def check_in_form(request):
    return render(request, 'employees/check_in_form.html')

@login_required
def attendance_list(request):
    today = timezone.now().date()
    attendances = Attendance.objects.filter(check_in_time__date=today).order_by('check_in_time')
    return render(request, 'employees/attendance_list.html', {'attendances': attendances})
