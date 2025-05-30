from django.contrib import admin
from .models import Employee, Attendance
import face_recognition
import numpy as np
from django.contrib import messages

class EmployeeAdmin(admin.ModelAdmin):
    list_display = ('name', 'email', 'position', 'created_at')

    def save_model(self, request, obj, form, change):
        photo = form.cleaned_data.get('photo')
        if photo:
            try:
                image = face_recognition.load_image_file(photo)
                encodings = face_recognition.face_encodings(image)

                if encodings and len(encodings[0]) == 128:
                    obj.image_encoding = encodings[0].astype(np.float64).tobytes()
                    messages.add_message(request, messages.SUCCESS, "✅ Encodage facial généré avec succès.")
                else:
                    messages.add_message(request, messages.ERROR, "❌ Aucun visage détecté dans l’image.")
            except Exception as e:
                messages.add_message(request, messages.ERROR, f"❌ Erreur lors de l'encodage facial : {e}")
        else:
            messages.add_message(request, messages.WARNING, "⚠️ Aucune image chargée.")

        super().save_model(request, obj, form, change)

admin.site.register(Employee, EmployeeAdmin)
admin.site.register(Attendance)
