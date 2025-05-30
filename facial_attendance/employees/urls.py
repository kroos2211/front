from django.urls import path
from . import views

urlpatterns = [
    path('', views.list_employees, name='list_employees'),
    path('ajouter/', views.add_employee, name='add_employee'),
    path('checkin/', views.check_in, name='check_in'),
    path('checkin_form/', views.check_in_form, name='check_in_form'),
    path('attendances/', views.attendance_list, name='attendance_list'), 
]
