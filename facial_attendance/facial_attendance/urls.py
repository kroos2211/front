from django.contrib import admin
from django.urls import path, include
from django.conf import settings
from django.conf.urls.static import static
from django.shortcuts import redirect  # <-- importer redirect

urlpatterns = [
    path('', lambda request: redirect('employees/')),  # redirection racine vers /employees/
    path('employees/', include('employees.urls')),
    path('admin/', admin.site.urls),
]

if settings.DEBUG:
    urlpatterns += static(settings.MEDIA_URL, document_root=settings.MEDIA_ROOT)
