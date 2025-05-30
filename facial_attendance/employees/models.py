from django.db import models
from django.core.exceptions import ValidationError
from django.utils.timezone import localtime

class Employee(models.Model):
    name = models.CharField(max_length=100)
    email = models.EmailField(unique=True)
    position = models.CharField(max_length=100)
    photo = models.ImageField(upload_to='photos/', blank=True, null=True)
    image_encoding = models.BinaryField(blank=True, null=True)
    created_at = models.DateTimeField(auto_now_add=True)

    def __str__(self):
        return self.name

class Attendance(models.Model):
    STATUS_CHOICES = [
        ('on_time', 'On Time'),
        ('late', 'Late'),
        ('absent', 'Absent'),
    ]

    employee = models.ForeignKey(Employee, on_delete=models.CASCADE)
    check_in_time = models.DateTimeField(auto_now_add=True)
    status = models.CharField(max_length=10, choices=STATUS_CHOICES)

    def clean(self):
        # Récupérer la date de check_in_time en local pour comparaison
        check_in_date = localtime(self.check_in_time).date() if self.check_in_time else None
        if check_in_date:
            # Vérifier si une entrée existe déjà pour cet employé ce jour-là
            exists = Attendance.objects.filter(
                employee=self.employee,
                check_in_time__date=check_in_date
            ).exclude(pk=self.pk).exists()
            if exists:
                raise ValidationError("Attendance for this employee already exists for today.")

    def __str__(self):
        return f"{self.employee.name} - {self.status} - {self.check_in_time.strftime('%Y-%m-%d')}"

    def save(self, *args, **kwargs):
        self.full_clean()  # appeler clean() avant sauvegarde
        super().save(*args, **kwargs)
