from django import forms
from .models import Employee

class EmployeeForm(forms.ModelForm):
    photo = forms.ImageField(required=True)

    class Meta:
        model = Employee
        fields = ['name', 'email', 'position', 'photo']
