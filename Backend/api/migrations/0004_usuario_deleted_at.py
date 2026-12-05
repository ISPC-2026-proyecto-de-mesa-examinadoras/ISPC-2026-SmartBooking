from django.db import migrations, models


class Migration(migrations.Migration):

    dependencies = [
        ('api', '0003_mensaje'),
    ]

    operations = [
        migrations.AddField(
            model_name='usuario',
            name='deleted_at',
            field=models.DateTimeField(blank=True, null=True),
        ),
    ]
