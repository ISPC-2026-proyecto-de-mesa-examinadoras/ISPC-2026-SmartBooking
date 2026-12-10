from django.db import migrations, models


class Migration(migrations.Migration):

    dependencies = [
        ('api', '0004_usuario_deleted_at'),
    ]

    operations = [
        migrations.AddField(
            model_name='usuario',
            name='informacion',
            field=models.TextField(blank=True, default=''),
        ),
    ]
